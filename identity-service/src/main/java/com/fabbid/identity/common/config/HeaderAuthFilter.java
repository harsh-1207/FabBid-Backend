package com.fabbid.identity.common.config;

import com.fabbid.identity.common.security.Actor;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public final class HeaderAuthFilter extends OncePerRequestFilter {
  private final String secret;

  public HeaderAuthFilter(String secret) {
    this.secret = secret;
  }

  public static boolean matches(String a, String b) {
    return a != null
        && b != null
        && MessageDigest.isEqual(
            a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
  }

  protected void doFilterInternal(HttpServletRequest r, HttpServletResponse w, FilterChain chain)
      throws java.io.IOException, ServletException {
    if (r.getRequestURI().equals("/swagger-ui.html")
        || r.getRequestURI().startsWith("/swagger-ui/")
        || r.getRequestURI().startsWith("/v3/api-docs")
        || r.getRequestURI().startsWith("/actuator/health")) {
      var anonymous = new UsernamePasswordAuthenticationToken("documentation", null, List.of());
      try {
        SecurityContextHolder.getContext().setAuthentication(anonymous);
        chain.doFilter(r, w);
      } finally {
        SecurityContextHolder.clearContext();
      }
      return;
    }
    if (!matches(secret, r.getHeader("X-Internal-Secret"))) {
      w.sendError(401);
      return;
    }
    String type = r.getHeader("X-Actor-Type");
    Actor actor;
    try {
      if ("COMPANY".equals(type)) {
        String role = r.getHeader("X-Company-Role");
        if (!Set.of("BUYER", "SUPPLIER", "ADMIN").contains(role))
          throw new IllegalArgumentException();
        long expiry = Long.parseLong(r.getHeader("X-Token-Expires-At"));
        if (expiry <= System.currentTimeMillis() / 1000) throw new IllegalArgumentException();
        actor =
            new Actor(
                type,
                UUID.fromString(r.getHeader("X-Company-Id")),
                role,
                null,
                r.getHeader("Authorization"),
                expiry);
      } else if ("SERVICE".equals(type)
          && r.getHeader("X-Service-Name") != null
          && r.getRequestURI().startsWith("/internal/v1/"))
        actor = new Actor(type, null, null, r.getHeader("X-Service-Name"), null, Long.MAX_VALUE);
      else if ("ANONYMOUS".equals(type)
          && ((r.getMethod().equals("POST")
                  && Set.of("/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/revoke")
                      .contains(r.getRequestURI()))
              || r.getRequestURI().startsWith("/v3/api-docs")
              || r.getRequestURI().startsWith("/swagger-ui")
              || Set.of(
                      "/actuator/health", "/actuator/health/readiness", "/actuator/health/liveness")
                  .contains(r.getRequestURI()))) actor = new Actor(type, null, null, null, null, 0);
      else throw new IllegalArgumentException();
    } catch (Exception ex) {
      w.sendError(401);
      return;
    }
    var roles =
        "SERVICE".equals(actor.type())
            ? List.of(new SimpleGrantedAuthority("ROLE_SERVICE"))
            : actor.role() == null
            ? List.<SimpleGrantedAuthority>of()
            : List.of(new SimpleGrantedAuthority("ROLE_" + actor.role()));
    var token = new UsernamePasswordAuthenticationToken(actor, null, roles);
    try {
      SecurityContextHolder.getContext().setAuthentication(token);
      chain.doFilter(r, w);
    } finally {
      SecurityContextHolder.clearContext();
    }
  }
}
