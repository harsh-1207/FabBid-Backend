package com.fabbid.procurement.quotation.dto.mapper;

import com.fabbid.procurement.quotation.dto.request.QuotationRequest;
import com.fabbid.procurement.quotation.dto.response.QuotationResponse;
import com.fabbid.procurement.quotation.entity.Quotation;
import java.util.*;

public final class QuotationMapper {
  private QuotationMapper() {}

  public static QuotationResponse toResponse(Quotation entity) {
    if (entity == null) return null;
    return new QuotationResponse(
        entity.id,
        entity.quoteNumber,
        entity.rfqId,
        entity.supplierCompanyId,
        entity.quotationStatus,
        entity.remarks,
        entity.version,
        entity.submittedAt,
        entity.updatedAt);
  }

  public static Quotation toEntity(QuotationRequest request) {
    Quotation quotation = new Quotation();
    quotation.remarks = request.remarks();
    return quotation;
  }

  public static Map<String, Object> toMap(Quotation entity) {
    QuotationResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("quoteNumber", dto.quoteNumber());
    m.put("rfqId", dto.rfqId());
    m.put("supplierCompanyId", dto.supplierCompanyId());
    m.put("quotationStatus", dto.quotationStatus());
    m.put("remarks", dto.remarks());
    m.put("version", dto.version());
    m.put("submittedAt", dto.submittedAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<Quotation> rows) {
    return rows.stream().map(QuotationMapper::toMap).toList();
  }
}
