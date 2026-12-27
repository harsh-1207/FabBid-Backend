package com.fabbid.procurement.common.config;

import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.security.Actor;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
public class FeignConfig {
  @Bean
  RequestInterceptor internalHeaders(@Value("${fabbid-security.internal-secret}") String secret) {
    return template -> {
      template.header("X-Service-Secret", secret);
      template.header("X-Service-Name", "procurement-service");
      var authentication = SecurityContextHolder.getContext().getAuthentication();
      if (authentication != null
          && authentication.getPrincipal() instanceof Actor actor
          && actor.bearer() != null) template.header("Authorization", actor.bearer());
    };
  }

  @Bean
  ErrorDecoder ownerErrors() {
    return (method, response) ->
        new ApiException(
            response.status() >= 400 && response.status() < 500 ? response.status() : 503,
            "Owner service rejected request (" + response.status() + ")");
  }
}
