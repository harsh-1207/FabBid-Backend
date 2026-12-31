package com.fabbid.gateway.common.config;

import java.util.*;
import org.springframework.cloud.gateway.route.*;
import org.springframework.cloud.gateway.route.builder.*;
import org.springframework.context.annotation.*;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.*;

@Configuration
public class GatewayRoutes {
  @Bean
  RouteLocator routes(RouteLocatorBuilder b) {
    var r = b.routes();
    r.route(
        "identity",
        p ->
            p.path(
                    "/api/v1/auth/**",
                    "/api/v1/companies/**",
                    "/api/v1/notifications/**",
                    "/api/v1/identity-administration/**",
                    "/internal/v1/identity/**")
                .uri("lb://identity-service"));
    r.route(
        "procurement",
        p ->
            p.path(
                    "/api/v1/rfqs/**",
                    "/api/v1/quotations/**",
                    "/api/v1/procurement-administration/**",
                    "/internal/v1/procurement/**")
                .uri("lb://procurement-service"));
    r.route("auction-ws", p -> p.path("/ws/auctions").uri("lb:ws://auction-service"));
    r.route(
        "auction",
        p ->
            p.path(
                    "/api/v1/auctions/**",
                    "/api/v1/auction-administration/**",
                    "/internal/v1/auction/**")
                .uri("lb://auction-service"));
    r.route(
        "order",
        p ->
            p.path("/api/v1/orders/**", "/api/v1/order-administration/**", "/internal/v1/orders/**")
                .uri("lb://order-service"));
    r.route("admin", p -> p.path("/api/v1/admin/**").uri("lb://admin-service"));
    for (String s : List.of("identity", "procurement", "auction", "order", "admin"))
      r.route(
          "docs-" + s,
          p ->
              p.path("/docs/" + s + "/**")
                  .filters(f -> f.stripPrefix(2))
                  .uri("lb://" + s + "-service"));
    return r.build();
  }

  @Bean
  CorsWebFilter cors(@org.springframework.beans.factory.annotation.Value("${fabbid.frontend-origin}") String origin) {
    CorsConfiguration c = new CorsConfiguration();
    c.setAllowedOrigins(
        List.of(origin));
    c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    c.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Correlation-Id"));
    c.setExposedHeaders(List.of("Content-Disposition"));
    c.setMaxAge(3600L);
    var source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", c);
    return new CorsWebFilter(source);
  }
}
