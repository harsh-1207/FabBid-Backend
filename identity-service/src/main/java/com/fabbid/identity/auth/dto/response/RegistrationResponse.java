package com.fabbid.identity.auth.dto.response;

import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.VerificationStatus;
import java.util.Map;
import java.util.UUID;

public record RegistrationResponse(
    UUID companyId,
    String companyName,
    CompanyRole companyRole,
    CompanyStatus status,
    VerificationStatus verificationStatus,
    String nextStep) {
  public static RegistrationResponse from(Map<String, Object> values) {
    return new RegistrationResponse(
        (UUID) values.get("companyId"),
        (String) values.get("companyName"),
        (CompanyRole) values.get("companyRole"),
        (CompanyStatus) values.get("status"),
        (VerificationStatus) values.get("verificationStatus"),
        (String) values.get("nextStep"));
  }
}
