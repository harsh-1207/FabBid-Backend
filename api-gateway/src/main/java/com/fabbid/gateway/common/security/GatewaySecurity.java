package com.fabbid.gateway.common.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.http.*;
import org.springframework.http.server.reactive.*;
import org.springframework.stereotype.Component;
import org.springframework.web.server.*;
import reactor.core.publisher.Mono;

@Component
public class GatewaySecurity implements WebFilter, Ordered {
  record Claims(String id, String role, long expires) {}

  record Ticket(Claims claims, long expiry) {}

  private final byte[] key;
  private final String secret;
  private final ConcurrentHashMap<String, Ticket> tickets = new ConcurrentHashMap<>();

  public GatewaySecurity(
      @Value("${fabbid-security.jwt-secret}") String jwt,
      @Value("${fabbid-security.internal-secret}") String secret) {
    key = jwt.getBytes(StandardCharsets.UTF_8);
    this.secret = secret;
    if (key.length < 32 || secret.length() < 32 || jwt.equals(secret))
      throw new IllegalStateException(
          "Distinct JWT_SECRET and INTERNAL_SECRET (32+ characters) are required");
  }

  public int getOrder() {
    return -100;
  }

  private Claims verify(String auth) throws Exception {
    if (auth == null || !auth.startsWith("Bearer ")) throw new IllegalArgumentException();
    SignedJWT jwt = SignedJWT.parse(auth.substring(7));
    var c = jwt.getJWTClaimsSet();
    if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm())
        || !jwt.verify(new MACVerifier(key))
        || !"fabbid-identity".equals(c.getIssuer())
        || !c.getAudience().contains("fabbid-api")
        || !"ACCESS".equals(c.getStringClaim("purpose"))
        || c.getExpirationTime() == null
        || c.getExpirationTime().getTime() <= System.currentTimeMillis()
        || c.getIssueTime() == null
        || c.getIssueTime().getTime() > System.currentTimeMillis() + 5000
        || c.getJWTID() == null) throw new IllegalArgumentException();
    String id = UUID.fromString(c.getSubject()).toString(), role = c.getStringClaim("role");
    if (!id.equals(c.getStringClaim("companyId"))
        || !Set.of("BUYER", "SUPPLIER", "ADMIN").contains(role))
      throw new IllegalArgumentException();
    return new Claims(id, role, c.getExpirationTime().getTime() / 1000);
  }

  private boolean same(String a, String b) {
    return a != null
        && MessageDigest.isEqual(
            a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
  }

  private boolean internal(String method, String path, String svc) {
    if (svc == null
        || !Set.of(
                "procurement-service",
                "auction-service",
                "order-service",
                "admin-service",
                "api-gateway")
            .contains(svc)) return false;
    if (path.matches("/internal/v1/identity/companies/[0-9a-fA-F-]{36}/eligibility")
        && method.equals("GET")) return true;
    if (svc.equals("api-gateway")) return false;
    if (path.matches("/internal/v1/identity/companies/[0-9a-fA-F-]{36}/supplier-profile")
        && method.equals("GET")) return svc.equals("procurement-service");
    if (path.equals("/internal/v1/identity/notifications") && method.equals("POST"))
      return !svc.equals("admin-service");
    if (path.equals("/internal/v1/identity/matching-suppliers") && method.equals("GET"))
      return svc.equals("procurement-service");
    if (path.matches("/internal/v1/procurement/rfqs/[0-9a-fA-F-]{36}/(snapshot|quotes)")
        && method.equals("GET")) return Set.of("auction-service", "order-service").contains(svc);
    if (path.matches("/internal/v1/procurement/rfqs/[0-9a-fA-F-]{36}/(open|cancel|freeze|award)")
        && method.equals("POST")) return svc.equals("auction-service");
    if (path.matches("/internal/v1/auction/(by-rfq|snapshot)/[0-9a-fA-F-]{36}")
        && method.equals("GET"))
      return Set.of("procurement-service", "order-service").contains(svc);
    if (path.matches("/internal/v1/auction/[0-9a-fA-F-]{36}/(enroll|unenroll)")
        && method.equals("POST")) return svc.equals("procurement-service");
    if (path.matches("/internal/v1/orders/(by-rfq|by-auction|snapshot|rating)/[0-9a-fA-F-]{36}")
        && method.equals("GET"))
      return Set.of("auction-service", "procurement-service").contains(svc);
    if (path.equals("/internal/v1/orders/from-auction") && method.equals("POST"))
      return svc.equals("auction-service");
    return false;
  }

  public Mono<Void> filter(ServerWebExchange ex, WebFilterChain chain) {
    var req = ex.getRequest();
    String path = req.getURI().getPath(), method = req.getMethod().name();
    if (method.equals("OPTIONS")) return chain.filter(ex);
    if (path.equals("/actuator/health")
        || path.startsWith("/swagger-ui")
        || path.equals("/v3/api-docs/swagger-config")) return chain.filter(ex);
    String type, svc = null;
    Claims c = null;
    String auth = req.getHeaders().getFirst("Authorization");
    try {
      if (path.equals("/ws/auctions")) {
        String t = req.getQueryParams().getFirst("ticket");
        Ticket ticket = t == null ? null : tickets.remove(t);
        if (ticket == null || ticket.expiry() < System.currentTimeMillis())
          return reject(ex, 401, "Invalid or expired ticket");
        c = ticket.claims();
        type = "COMPANY";
      } else if (path.startsWith("/internal/v1/")) {
        svc = req.getHeaders().getFirst("X-Service-Name");
        if (!same(req.getHeaders().getFirst("X-Service-Secret"), secret)
            || !internal(method, path, svc)) return reject(ex, 403, "Internal route forbidden");
        type = "SERVICE";
      } else if (method.equals("POST")
              && Set.of("/api/v1/auth/login", "/api/v1/auth/register", "/api/v1/auth/refresh", "/api/v1/auth/revoke").contains(path)
          || method.equals("GET")
              && path.matches(
                  "/docs/(identity|procurement|auction|order|admin)/(v3/api-docs.*|swagger-ui.*|actuator/health)"))
        type = "ANONYMOUS";
      else {
        c = verify(auth);
        type = "COMPANY";
      }
    } catch (Exception e) {
      return reject(ex, 401, "Invalid or expired access token");
    }
    if (path.equals("/api/v1/auctions/ws-ticket") && method.equals("POST")) {
      if (c == null) return reject(ex, 401, "Authentication required");
      Claims issued = c;
      return org.springframework.web.reactive.function.client.WebClient.create(
              System.getenv().getOrDefault("GATEWAY_URL", "http://localhost:8080"))
          .get()
          .uri("/internal/v1/identity/companies/" + issued.id() + "/eligibility")
          .header("X-Service-Secret", secret)
          .header("X-Service-Name", "api-gateway")
          .retrieve()
          .bodyToMono(Map.class)
          .timeout(java.time.Duration.ofSeconds(5))
          .flatMap(
              e -> {
                if (!"ACTIVE".equals(e.get("status"))
                    || !"APPROVED".equals(e.get("verificationStatus"))
                    || !issued.role().equals(e.get("companyRole")))
                  return reject(ex, 403, "Company not eligible");
                long time = System.currentTimeMillis();
                tickets.entrySet().removeIf(t -> t.getValue().expiry() < time);
                if (tickets.size() >= 10000) return reject(ex, 429, "Too many outstanding tickets");
                String id = UUID.randomUUID() + "-" + UUID.randomUUID();
                long expiry = Math.min(time + 30000, issued.expires() * 1000);
                if (expiry <= time) return reject(ex, 401, "Access expired");
                tickets.put(id, new Ticket(issued, expiry));
                ex.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                return ex.getResponse()
                    .writeWith(
                        Mono.just(
                            ex.getResponse()
                                .bufferFactory()
                                .wrap(
                                    ("{\"ticket\":\""
                                            + id
                                            + "\",\"expiresAt\":\""
                                            + Instant.ofEpochMilli(expiry)
                                            + "\"}")
                                        .getBytes(StandardCharsets.UTF_8))));
              })
          .onErrorResume(e -> reject(ex, 503, "Eligibility service unavailable"));
    }
    Claims claims = c;
    String finalSvc = svc;
    String actor = type;
    ServerHttpRequest.Builder builder =
        req.mutate()
            .headers(
                h -> {
                  for (String k : new ArrayList<>(h.keySet()))
                    if (k.toLowerCase(Locale.ROOT)
                        .matches(
                            "x-(internal-.*|actor-.*|company-.*|service-.*|token-.*|correlation-id)"))
                      h.remove(k);
                  h.set("X-Internal-Secret", secret);
                  h.set("X-Actor-Type", actor);
                  h.set("X-Correlation-Id", UUID.randomUUID().toString());
                  if (claims != null) {
                    h.set("X-Company-Id", claims.id());
                    h.set("X-Company-Role", claims.role());
                    h.set("X-Token-Expires-At", Long.toString(claims.expires()));
                  }
                  if (finalSvc != null) {
                    h.set("X-Service-Name", finalSvc);
                    h.remove("Authorization");
                  }
                });
    if (path.equals("/ws/auctions"))
      builder.uri(
          org.springframework.web.util.UriComponentsBuilder.fromUri(req.getURI())
              .replaceQuery(null)
              .build(true)
              .toUri());
    return chain.filter(ex.mutate().request(builder.build()).build());
  }

  private Mono<Void> reject(ServerWebExchange ex, int status, String message) {
    ex.getResponse().setStatusCode(HttpStatusCode.valueOf(status));
    ex.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
    return ex.getResponse()
        .writeWith(
            Mono.just(
                ex.getResponse()
                    .bufferFactory()
                    .wrap(
                        ("{\"status\":" + status + ",\"message\":\"" + message + "\"}")
                            .getBytes(StandardCharsets.UTF_8))));
  }
}
