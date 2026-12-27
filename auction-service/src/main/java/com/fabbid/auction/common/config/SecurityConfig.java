package com.fabbid.auction.common.config;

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
            .requestMatchers("/internal/v1/auction/**")
            .hasRole("SERVICE")
            .requestMatchers("/api/v1/auction-administration/**")
            .hasRole("ADMIN")
            .requestMatchers(HttpMethod.GET, "/ws/auctions")
            .hasAnyRole("BUYER", "SUPPLIER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/auctions", "/api/v1/auctions/*/finalize")
            .hasRole("BUYER")
            .requestMatchers(HttpMethod.PUT, "/api/v1/auctions/*")
            .hasAnyRole("BUYER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/auctions/*/cancel")
            .hasAnyRole("BUYER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/v1/auctions/*/bids", "/api/v1/auctions/*/participants/me/join")
            .hasRole("SUPPLIER")
            .requestMatchers(HttpMethod.GET, "/api/v1/auctions", "/api/v1/auctions/**")
            .hasAnyRole("BUYER", "SUPPLIER", "ADMIN")
            .anyRequest().denyAll())
        .addFilterBefore(new HeaderAuthFilter(secret), UsernamePasswordAuthenticationFilter.class)
        .build();
  }

}
