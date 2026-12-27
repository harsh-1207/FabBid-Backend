package com.fabbid.identity.companies.dto.mapper;

import com.fabbid.identity.auth.dto.request.RegisterRequest;
import com.fabbid.identity.companies.dto.response.CompanyResponse;
import com.fabbid.identity.companies.dto.response.CompanySummaryResponse;
import com.fabbid.identity.companies.entity.Company;
import java.util.*;

public final class CompanyMapper {
  private CompanyMapper() {}

  public static CompanyResponse toResponse(Company entity) {
    if (entity == null) return null;
    return new CompanyResponse(
        entity.id,
        entity.companyName,
        entity.companyRole,
        entity.gstNumber,
        entity.registrationNumber,
        entity.industry,
        entity.website,
        entity.email,
        entity.contactNumber,
        entity.addressLine1,
        entity.addressLine2,
        entity.city,
        entity.stateName,
        entity.postalCode,
        entity.country,
        entity.verificationStatus,
        entity.status,
        entity.emailVerified,
        entity.lastLoginAt,
        entity.version,
        entity.createdAt,
        entity.updatedAt);
  }

  public static CompanySummaryResponse toSummary(Company entity) {
    return new CompanySummaryResponse(entity.id, entity.companyName, entity.companyRole,
        entity.industry, entity.status, entity.verificationStatus, entity.emailVerified);
  }

  public static Company toEntity(RegisterRequest request) {
    Company company = new Company();
    company.companyName = request.companyName();
    company.email = request.email();
    company.companyRole = request.companyRole();
    company.industry = request.industry();
    return company;
  }

  public static Map<String, Object> toMap(Company entity) {
    CompanyResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("companyName", dto.companyName());
    m.put("companyRole", dto.companyRole());
    m.put("gstNumber", dto.gstNumber());
    m.put("registrationNumber", dto.registrationNumber());
    m.put("industry", dto.industry());
    m.put("website", dto.website());
    m.put("email", dto.email());
    m.put("contactNumber", dto.contactNumber());
    m.put("addressLine1", dto.addressLine1());
    m.put("addressLine2", dto.addressLine2());
    m.put("city", dto.city());
    m.put("stateName", dto.stateName());
    m.put("postalCode", dto.postalCode());
    m.put("country", dto.country());
    m.put("verificationStatus", dto.verificationStatus());
    m.put("status", dto.status());
    m.put("emailVerified", dto.emailVerified());
    m.put("lastLoginAt", dto.lastLoginAt());
    m.put("version", dto.version());
    m.put("createdAt", dto.createdAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<Company> rows) {
    return rows.stream().map(CompanyMapper::toMap).toList();
  }
}
