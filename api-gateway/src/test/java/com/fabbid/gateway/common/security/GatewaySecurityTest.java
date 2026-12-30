package com.fabbid.gateway.common.security;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class GatewaySecurityTest {
 private GatewaySecurity filter=new GatewaySecurity("a".repeat(32),"b".repeat(32));
 @Test void protectedWithoutTokenRejected(){var exchange=MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/orders").build());WebFilterChain chain=mock(WebFilterChain.class);filter.filter(exchange,chain).block();assertEquals(HttpStatus.UNAUTHORIZED,exchange.getResponse().getStatusCode());verifyNoInteractions(chain);}
 @Test void refreshRouteAllowed(){var exchange=MockServerWebExchange.from(MockServerHttpRequest.post("/api/v1/auth/refresh").build());WebFilterChain chain=mock(WebFilterChain.class);when(chain.filter(any())).thenReturn(Mono.empty());filter.filter(exchange,chain).block();verify(chain).filter(any());}
 @Test void secretsMustDiffer(){assertThrows(IllegalStateException.class,()->new GatewaySecurity("a".repeat(32),"a".repeat(32)));}
}
