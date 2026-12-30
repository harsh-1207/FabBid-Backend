package com.fabbid.procurement.quotation.dto.mapper;

import com.fabbid.procurement.quotation.dto.response.QuotationItemResponse;
import com.fabbid.procurement.quotation.entity.QuotationItem;
import java.util.*;

public final class QuotationItemMapper {
  private QuotationItemMapper() {}

  public static QuotationItemResponse toResponse(QuotationItem entity) {
    if (entity == null) return null;
    return new QuotationItemResponse(
        entity.id,
        entity.quotationId,
        entity.rfqItemId,
        entity.unitPrice,
        entity.leadTimeDays,
        entity.remarks);
  }

  public static Map<String, Object> toMap(QuotationItem entity) {
    QuotationItemResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("quotationId", dto.quotationId());
    m.put("rfqItemId", dto.rfqItemId());
    m.put("unitPrice", dto.unitPrice());
    m.put("leadTimeDays", dto.leadTimeDays());
    m.put("remarks", dto.remarks());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<QuotationItem> rows) {
    return rows.stream().map(QuotationItemMapper::toMap).toList();
  }
}
