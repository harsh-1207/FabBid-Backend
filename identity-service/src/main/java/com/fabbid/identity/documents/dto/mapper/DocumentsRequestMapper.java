package com.fabbid.identity.documents.dto.mapper;

import com.fabbid.identity.documents.dto.request.DocumentReviewRequest;
import java.util.*;

public final class DocumentsRequestMapper {
  private DocumentsRequestMapper() {}

  public static Map<String, Object> toFields(DocumentReviewRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.status() != null) m.put("status", dto.status());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    if (dto.reason() != null) m.put("reason", dto.reason());
    if (dto.version() != null) m.put("version", dto.version());
    return m;
  }
}
