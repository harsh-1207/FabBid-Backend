package com.fabbid.identity.companies.dto.mapper;

import com.fabbid.identity.companies.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.identity.companies.entity.CompanyVerificationHistory;
import java.util.*;

public final class CompanyVerificationHistoryMapper {
  private CompanyVerificationHistoryMapper() {}

  public static CompanyVerificationHistoryResponse toResponse(CompanyVerificationHistory entity) {
    if (entity == null) return null;
    return new CompanyVerificationHistoryResponse(
        entity.id,
        entity.companyId,
        entity.previousStatus,
        entity.newStatus,
        entity.action,
        entity.remarks,
        entity.changedBy,
        entity.changedAt);
  }

  public static Map<String, Object> toMap(CompanyVerificationHistory entity) {
    CompanyVerificationHistoryResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("companyId", dto.companyId());
    m.put("previousStatus", dto.previousStatus());
    m.put("newStatus", dto.newStatus());
    m.put("action", dto.action());
    m.put("remarks", dto.remarks());
    m.put("changedBy", dto.changedBy());
    m.put("changedAt", dto.changedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<CompanyVerificationHistory> rows) {
    return rows.stream().map(CompanyVerificationHistoryMapper::toMap).toList();
  }
}
