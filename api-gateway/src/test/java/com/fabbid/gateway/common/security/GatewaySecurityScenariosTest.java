package com.fabbid.gateway.common.security;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.http.*;
import org.springframework.web.server.*;
import reactor.core.publisher.Mono;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class GatewaySecurityScenariosTest {
  private static final String JWT="j".repeat(32), INTERNAL="i".repeat(32);
  private final GatewaySecurity filter=new GatewaySecurity(JWT,INTERNAL);
  private final UUID id=UUID.randomUUID();
  private String token(String role,String issuer,String audience,String purpose,Instant issued,Instant expiry,String subject,String companyId,String key,boolean jti) throws Exception {
    var b=new JWTClaimsSet.Builder().subject(subject).issuer(issuer).audience(audience).issueTime(Date.from(issued)).expirationTime(Date.from(expiry)).claim("role",role).claim("purpose",purpose).claim("companyId",companyId);
    if(jti)b.jwtID(UUID.randomUUID().toString());var signed=new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),b.build());signed.sign(new MACSigner(key.getBytes(java.nio.charset.StandardCharsets.UTF_8)));return "Bearer "+signed.serialize();
  }
  private String token(String role) throws Exception {return token(role,"fabbid-identity","fabbid-api","ACCESS",Instant.now().minusSeconds(1),Instant.now().plusSeconds(300),id.toString(),id.toString(),JWT,true);}
  private void allowed(MockServerHttpRequest request,String actor) {var e=MockServerWebExchange.from(request);var chain=mock(WebFilterChain.class);when(chain.filter(any())).thenReturn(Mono.empty());filter.filter(e,chain).block();var capture=org.mockito.ArgumentCaptor.forClass(ServerWebExchange.class);verify(chain).filter(capture.capture());if(actor!=null){assertEquals(actor,capture.getValue().getRequest().getHeaders().getFirst("X-Actor-Type"));assertEquals(INTERNAL,capture.getValue().getRequest().getHeaders().getFirst("X-Internal-Secret"));}}
  private void rejected(MockServerHttpRequest request,int code) {var e=MockServerWebExchange.from(request);var chain=mock(WebFilterChain.class);filter.filter(e,chain).block();assertEquals(code,e.getResponse().getStatusCode().value());verifyNoInteractions(chain);}
  private MockServerHttpRequest internal(HttpMethod method,String path,String service,String secret) {return MockServerHttpRequest.method(method,path).header("X-Service-Name",service).header("X-Service-Secret",secret).build();}
  private void jwtRejected(String jwt) {rejected(MockServerHttpRequest.get("/api/v1/orders").header("Authorization",jwt).build(),401);}
  @Nested class PositiveTests {
    @Test void anonymousLogin() {allowed(MockServerHttpRequest.post("/api/v1/auth/login").build(),"ANONYMOUS");}
    @Test void anonymousRegistration() {allowed(MockServerHttpRequest.post("/api/v1/auth/register").build(),"ANONYMOUS");}
    @Test void anonymousRevoke() {allowed(MockServerHttpRequest.post("/api/v1/auth/revoke").build(),"ANONYMOUS");}
    @Test void health() {allowed(MockServerHttpRequest.get("/actuator/health").build(),null);}
    @Test void swaggerDocs() {allowed(MockServerHttpRequest.get("/docs/identity/v3/api-docs").build(),"ANONYMOUS");}
    @Test void preflight() {allowed(MockServerHttpRequest.options("/api/v1/orders").build(),null);}
    @Test void buyerToken() throws Exception {allowed(MockServerHttpRequest.get("/api/v1/orders").header("Authorization",token("BUYER")).build(),"COMPANY");}
    @Test void supplierToken() throws Exception {allowed(MockServerHttpRequest.get("/api/v1/orders").header("Authorization",token("SUPPLIER")).build(),"COMPANY");}
    @Test void adminToken() throws Exception {allowed(MockServerHttpRequest.get("/api/v1/admin/dashboard").header("Authorization",token("ADMIN")).build(),"COMPANY");}
    @Test void procurementCanMatchSuppliers() {allowed(internal(HttpMethod.GET,"/internal/v1/identity/matching-suppliers","procurement-service",INTERNAL),"SERVICE");}
    @Test void auctionCanFreezeQuotes() {allowed(internal(HttpMethod.POST,"/internal/v1/procurement/rfqs/"+id+"/freeze","auction-service",INTERNAL),"SERVICE");}
    @Test void orderCanReadAuction() {allowed(internal(HttpMethod.GET,"/internal/v1/auction/snapshot/"+id,"order-service",INTERNAL),"SERVICE");}
    @Test void auctionCanCreateOrder() {allowed(internal(HttpMethod.POST,"/internal/v1/orders/from-auction","auction-service",INTERNAL),"SERVICE");}
    @Test void gatewayCanCheckEligibility() {allowed(internal(HttpMethod.GET,"/internal/v1/identity/companies/"+id+"/eligibility","api-gateway",INTERNAL),"SERVICE");}
    @Test void procurementCanEnroll() {allowed(internal(HttpMethod.POST,"/internal/v1/auction/"+id+"/enroll","procurement-service",INTERNAL),"SERVICE");}
  }
  @Nested class NegativeTests {
    @Test void malformedToken() {jwtRejected("Bearer abc");}
    @Test void basicAuthRejected() {jwtRejected("Basic abc");}
    @Test void getLoginNotPublic() {rejected(MockServerHttpRequest.get("/api/v1/auth/login").build(),401);}
    @Test void websocketWithoutTicket() {rejected(MockServerHttpRequest.get("/ws/auctions").build(),401);}
    @Test void unknownTicket() {rejected(MockServerHttpRequest.get("/ws/auctions?ticket=unknown").build(),401);}
    @Test void incorrectInternalSecret() {rejected(internal(HttpMethod.GET,"/internal/v1/identity/matching-suppliers","procurement-service","wrong"),403);}
    @Test void unknownInternalService() {rejected(internal(HttpMethod.GET,"/internal/v1/identity/matching-suppliers","unknown",INTERNAL),403);}
    @Test void adminCannotCreateOrder() {rejected(internal(HttpMethod.POST,"/internal/v1/orders/from-auction","admin-service",INTERNAL),403);}
    @Test void orderCannotFreezeRfq() {rejected(internal(HttpMethod.POST,"/internal/v1/procurement/rfqs/"+id+"/freeze","order-service",INTERNAL),403);}
    @Test void gatewayCannotNotify() {rejected(internal(HttpMethod.POST,"/internal/v1/identity/notifications","api-gateway",INTERNAL),403);}
    @Test void wrongInternalVerb() {rejected(internal(HttpMethod.DELETE,"/internal/v1/identity/matching-suppliers","procurement-service",INTERNAL),403);}
    @Test void wrongRole() throws Exception {jwtRejected(token("UNKNOWN"));}
    @Test void invalidSignature() throws Exception {jwtRejected(token("BUYER","fabbid-identity","fabbid-api","ACCESS",Instant.now(),Instant.now().plusSeconds(300),id.toString(),id.toString(),"x".repeat(32),true));}
    @Test void wrongIssuer() throws Exception {jwtRejected(token("BUYER","other","fabbid-api","ACCESS",Instant.now(),Instant.now().plusSeconds(300),id.toString(),id.toString(),JWT,true));}
    @Test void wrongAudience() throws Exception {jwtRejected(token("BUYER","fabbid-identity","other","ACCESS",Instant.now(),Instant.now().plusSeconds(300),id.toString(),id.toString(),JWT,true));}
    @Test void wrongPurpose() throws Exception {jwtRejected(token("BUYER","fabbid-identity","fabbid-api","REFRESH",Instant.now(),Instant.now().plusSeconds(300),id.toString(),id.toString(),JWT,true));}
    @Test void mismatchedCompanyId() throws Exception {jwtRejected(token("BUYER","fabbid-identity","fabbid-api","ACCESS",Instant.now(),Instant.now().plusSeconds(300),id.toString(),UUID.randomUUID().toString(),JWT,true));}
    @Test void shortJwtSecret() {assertThrows(IllegalStateException.class,()->new GatewaySecurity("x",INTERNAL));}
    @Test void shortInternalSecret() {assertThrows(IllegalStateException.class,()->new GatewaySecurity(JWT,"x"));}
  }
  @Nested class EdgeTests {
    @Test void expiredToken() throws Exception {jwtRejected(token("BUYER","fabbid-identity","fabbid-api","ACCESS",Instant.now().minusSeconds(600),Instant.now().minusSeconds(1),id.toString(),id.toString(),JWT,true));}
    @Test void futureIssuedToken() throws Exception {jwtRejected(token("BUYER","fabbid-identity","fabbid-api","ACCESS",Instant.now().plusSeconds(60),Instant.now().plusSeconds(300),id.toString(),id.toString(),JWT,true));}
    @Test void missingJti() throws Exception {jwtRejected(token("BUYER","fabbid-identity","fabbid-api","ACCESS",Instant.now(),Instant.now().plusSeconds(300),id.toString(),id.toString(),JWT,false));}
    @Test void invalidUuidSubject() throws Exception {jwtRejected(token("BUYER","fabbid-identity","fabbid-api","ACCESS",Instant.now(),Instant.now().plusSeconds(300),"bad","bad",JWT,true));}
    @Test void spoofedCompanyHeaderOverwritten() throws Exception {var e=MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/orders").header("Authorization",token("BUYER")).header("X-Company-Role","ADMIN").header("X-Company-Id",UUID.randomUUID().toString()).build());var chain=mock(WebFilterChain.class);when(chain.filter(any())).thenReturn(Mono.empty());filter.filter(e,chain).block();var capture=org.mockito.ArgumentCaptor.forClass(ServerWebExchange.class);verify(chain).filter(capture.capture());assertEquals("BUYER",capture.getValue().getRequest().getHeaders().getFirst("X-Company-Role"));assertEquals(id.toString(),capture.getValue().getRequest().getHeaders().getFirst("X-Company-Id"));}
  }
}
