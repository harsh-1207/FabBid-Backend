package com.fabbid.identity.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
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
            .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/revoke")
            .permitAll()
            .requestMatchers("/internal/v1/identity/**")
            .hasRole("SERVICE")
            .requestMatchers("/api/v1/identity-administration/**")
            .hasRole("ADMIN")
            .requestMatchers("/api/v1/auth/me", "/api/v1/auth/logout", "/api/v1/companies/me", "/api/v1/companies/me/**", "/api/v1/notifications", "/api/v1/notifications/**")
            .hasAnyRole("BUYER", "SUPPLIER", "ADMIN")
            .anyRequest().denyAll())
        .addFilterBefore(new HeaderAuthFilter(secret), UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }
}
