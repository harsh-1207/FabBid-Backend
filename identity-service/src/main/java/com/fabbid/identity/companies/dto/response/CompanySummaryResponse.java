package com.fabbid.identity.companies.dto.response;

import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import java.util.Map;
import java.util.UUID;

public record CompanySummaryResponse(
    UUID id,
    String companyName,
    CompanyRole companyRole,
    Industry industry,
    CompanyStatus status,
    VerificationStatus verificationStatus,
    Boolean emailVerified) {
  public static CompanySummaryResponse from(Map<String, Object> values) {
    return new CompanySummaryResponse(
        (UUID) values.get("id"),
        (String) values.get("companyName"),
        (CompanyRole) values.get("companyRole"),
        (Industry) values.get("industry"),
        (CompanyStatus) values.get("status"),
        (VerificationStatus) values.get("verificationStatus"),
        (Boolean) values.get("emailVerified"));
  }
}
