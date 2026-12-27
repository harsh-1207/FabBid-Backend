package com.fabbid.procurement.rfq.dto.mapper;

import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.dto.response.RfqResponse;
import com.fabbid.procurement.rfq.entity.Rfq;
import java.util.*;

public final class RfqMapper {
  private RfqMapper() {}

  public static RfqResponse toResponse(Rfq entity) {
    if (entity == null) return null;
    return new RfqResponse(
        entity.id,
        entity.rfqNumber,
        entity.buyerCompanyId,
        entity.title,
        entity.description,
        entity.industry,
        entity.currencyCode,
        entity.quotationSubmittionDeadline,
        entity.expectedDeliveryDate,
        entity.budgetAmount,
        entity.deliveryLocation,
        entity.termsAndConditions,
        entity.rfqStatus,
        entity.publishedAt,
        entity.version,
        entity.createdAt,
        entity.updatedAt);
  }

  public static Rfq toEntity(RfqRequest request) {
    Rfq rfq = new Rfq();
    rfq.title = request.title();
    rfq.description = request.description();
    rfq.industry = request.industry();
    rfq.currencyCode = request.currencyCode();
    rfq.quotationSubmittionDeadline = request.quotationSubmittionDeadline();
    rfq.expectedDeliveryDate = request.expectedDeliveryDate();
    rfq.budgetAmount = request.budgetAmount();
    rfq.deliveryLocation = request.deliveryLocation();
    rfq.termsAndConditions = request.termsAndConditions();
    return rfq;
  }

  public static Map<String, Object> toMap(Rfq entity) {
    RfqResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("rfqNumber", dto.rfqNumber());
    m.put("buyerCompanyId", dto.buyerCompanyId());
    m.put("title", dto.title());
    m.put("description", dto.description());
    m.put("industry", dto.industry());
    m.put("currencyCode", dto.currencyCode());
    m.put("quotationSubmittionDeadline", dto.quotationSubmittionDeadline());
    m.put("expectedDeliveryDate", dto.expectedDeliveryDate());
    m.put("budgetAmount", dto.budgetAmount());
    m.put("deliveryLocation", dto.deliveryLocation());
    m.put("termsAndConditions", dto.termsAndConditions());
    m.put("rfqStatus", dto.rfqStatus());
    m.put("publishedAt", dto.publishedAt());
    m.put("version", dto.version());
    m.put("createdAt", dto.createdAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<Rfq> rows) {
    return rows.stream().map(RfqMapper::toMap).toList();
  }
}
