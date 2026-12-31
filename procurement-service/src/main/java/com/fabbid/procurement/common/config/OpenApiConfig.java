package com.fabbid.procurement.common.config;

import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
  @Bean
  io.swagger.v3.oas.models.OpenAPI openAPI(@org.springframework.beans.factory.annotation.Value("${fabbid.public-gateway}") String gateway) {
    return new io.swagger.v3.oas.models.OpenAPI()
        .servers(
            java.util.List.of(
                new io.swagger.v3.oas.models.servers.Server().url(gateway)))
        .components(
            new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes(
                    "bearerAuth",
                    new io.swagger.v3.oas.models.security.SecurityScheme()
                        .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
        .addSecurityItem(
            new io.swagger.v3.oas.models.security.SecurityRequirement().addList("bearerAuth"));
  }
}
