package com.fabbid.procurement.rfq.dto.mapper;

import com.fabbid.procurement.rfq.dto.response.RfqDocumentResponse;
import com.fabbid.procurement.rfq.entity.RfqDocument;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

public final class RfqDocumentMapper {
  private RfqDocumentMapper() {}

  public static RfqDocumentResponse toResponse(RfqDocument entity) {
    if (entity == null) return null;
    return new RfqDocumentResponse(
        entity.id,
        entity.rfqItemId,
        entity.documentType,
        fileMetadata(entity.fileMetadata),
        entity.uploadedAt);
  }

  public static Map<String, Object> toMap(RfqDocument entity) {
    RfqDocumentResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("rfqItemId", dto.rfqItemId());
    m.put("documentType", dto.documentType());
    m.put("fileMetadata", dto.fileMetadata());
    m.put("uploadedAt", dto.uploadedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<RfqDocument> rows) {
    return rows.stream().map(RfqDocumentMapper::toMap).toList();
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
