package com.fabbid.identity.documents.dto.mapper;

import com.fabbid.identity.documents.dto.response.CompanyDocumentResponse;
import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

public final class CompanyDocumentMapper {
  private CompanyDocumentMapper() {}

  public static CompanyDocumentResponse toResponse(CompanyDocument entity) {
    if (entity == null) return null;
    return new CompanyDocumentResponse(
        entity.id,
        entity.companyId,
        entity.documentType,
        fileMetadata(entity.fileMetadata),
        entity.documentStatus,
        entity.uploadedAt,
        entity.reviewedBy,
        entity.reviewedAt,
        entity.reviewRemarks,
        entity.version);
  }

  public static Map<String, Object> toMap(CompanyDocument entity) {
    CompanyDocumentResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("companyId", dto.companyId());
    m.put("documentType", dto.documentType());
    m.put("fileMetadata", dto.fileMetadata());
    m.put("documentStatus", dto.documentStatus());
    m.put("uploadedAt", dto.uploadedAt());
    m.put("reviewedBy", dto.reviewedBy());
    m.put("reviewedAt", dto.reviewedAt());
    m.put("reviewRemarks", dto.reviewRemarks());
    m.put("version", dto.version());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<CompanyDocument> rows) {
    return rows.stream().map(CompanyDocumentMapper::toMap).toList();
  }

  private static Object fileMetadata(String json) {
    if (json == null) return null;
    try {
      return new ObjectMapper().readValue(json, Object.class);
    } catch (Exception e) {
      return json;
    }
  }
}
