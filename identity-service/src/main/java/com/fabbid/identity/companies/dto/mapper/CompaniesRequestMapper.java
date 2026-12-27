package com.fabbid.identity.companies.dto.mapper;

import com.fabbid.identity.companies.dto.request.ChangePasswordRequest;
import com.fabbid.identity.companies.dto.request.CompanyDecisionRequest;
import com.fabbid.identity.companies.dto.request.VerificationSubmitRequest;
import java.util.*;

public final class CompaniesRequestMapper {
  private CompaniesRequestMapper() {}

  public static Map<String, Object> toFields(VerificationSubmitRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.version() != null) m.put("version", dto.version());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }

  public static Map<String, Object> toFields(CompanyDecisionRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    if (dto.reason() != null) m.put("reason", dto.reason());
    if (dto.version() != null) m.put("version", dto.version());
    return m;
  }

  public static Map<String, Object> toFields(ChangePasswordRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.currentPassword() != null) m.put("currentPassword", dto.currentPassword());
    if (dto.newPassword() != null) m.put("newPassword", dto.newPassword());
    if (dto.version() != null) m.put("version", dto.version());
    return m;
  }
}
