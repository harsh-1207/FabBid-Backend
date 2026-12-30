package com.fabbid.order.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
  @Bean
  SecurityFilterChain filter(
      HttpSecurity http, @Value("${fabbid-security.internal-secret}") String secret)
      throws Exception {
    if (secret.length() < 32)
      throw new IllegalStateException("INTERNAL_SECRET must have at least 32 characters");
    return http.csrf(c -> c.disable())
        .httpBasic(c -> c.disable())
        .formLogin(c -> c.disable())
        .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            // Swagger and health remain available locally. The filter verifies gateway traffic.
            .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**", "/actuator/health", "/actuator/health/**").permitAll()
            .requestMatchers("/internal/v1/orders/**")
            .hasRole("SERVICE")
            .requestMatchers("/api/v1/order-administration/**")
            .hasRole("ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/orders/*/accept", "/api/v1/orders/*/reject", "/api/v1/orders/*/start-production", "/api/v1/orders/*/dispatch", "/api/v1/orders/*/ready-for-dispatch", "/api/v1/orders/*/payments/*/review")
            .hasRole("SUPPLIER")
            .requestMatchers(HttpMethod.POST, "/api/v1/orders/*/cancel", "/api/v1/orders/*/confirm-delivery", "/api/v1/orders/*/feedback", "/api/v1/orders/*/payments/*/proof")
            .hasRole("BUYER")
            .requestMatchers(HttpMethod.PUT, "/api/v1/orders/*/feedback", "/api/v1/orders/*/payments/*/proof")
            .hasRole("BUYER")
            .requestMatchers(HttpMethod.POST, "/api/v1/orders/*/feedback/moderate")
            .hasRole("ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/orders/*/feedback/eligibility", "/api/v1/orders/*/supplier-rating")
            .hasRole("BUYER")
            .requestMatchers(HttpMethod.GET, "/api/v1/orders/*/feedback")
            .hasAnyRole("BUYER", "ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/v1/orders", "/api/v1/orders/**")
            .hasAnyRole("BUYER", "SUPPLIER", "ADMIN")
            .anyRequest().denyAll())
        .addFilterBefore(new HeaderAuthFilter(secret), UsernamePasswordAuthenticationFilter.class)
        .build();
  }

}
