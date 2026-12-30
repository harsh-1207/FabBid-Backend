package com.fabbid.procurement.quotation.dto.mapper;

import com.fabbid.procurement.quotation.dto.request.QuotationActionRequest;
import com.fabbid.procurement.quotation.dto.request.QuotationItemRequest;
import com.fabbid.procurement.quotation.dto.request.QuotationRequest;
import java.util.*;

public final class QuotationRequestMapper {
  private QuotationRequestMapper() {}

  public static Map<String, Object> toFields(QuotationRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    if (dto.items() != null) m.put("items", dto.items().stream().map(QuotationRequestMapper::toFields).toList());
    if (dto.version() != null) m.put("version", dto.version());
    return m;
  }

  public static Map<String, Object> toFields(QuotationActionRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.version() != null) m.put("version", dto.version());
    if (dto.reason() != null) m.put("reason", dto.reason());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }

  public static Map<String, Object> toFields(QuotationItemRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.rfqItemId() != null) m.put("rfqItemId", dto.rfqItemId());
    if (dto.unitPrice() != null) m.put("unitPrice", dto.unitPrice());
    if (dto.leadTimeDays() != null) m.put("leadTimeDays", dto.leadTimeDays());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }
}
