package com.fabbid.identity.auth.dto.response;

import com.fabbid.identity.companies.dto.response.CompanySummaryResponse;
import java.util.Map;

public record LoginResponse(
    String accessToken, String tokenType, int expiresIn, CompanySummaryResponse company, String refreshToken) {
  @SuppressWarnings("unchecked")
  public static LoginResponse from(Map<String, Object> values) {
    return new LoginResponse(
        (String) values.get("accessToken"),
        (String) values.get("tokenType"),
        ((Number) values.get("expiresIn")).intValue(),
        CompanySummaryResponse.from((Map<String, Object>) values.get("company")), (String) values.get("refreshToken"));
  }
}
