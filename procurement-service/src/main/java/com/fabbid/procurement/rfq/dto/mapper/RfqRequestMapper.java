package com.fabbid.procurement.rfq.dto.mapper;

import com.fabbid.procurement.rfq.dto.request.AuctionSyncRequest;
import com.fabbid.procurement.rfq.dto.request.CancelRfqRequest;
import com.fabbid.procurement.rfq.dto.request.PublishRfqRequest;
import com.fabbid.procurement.rfq.dto.request.RfqItemRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import java.util.*;

public final class RfqRequestMapper {
  private RfqRequestMapper() {}

  public static Map<String, Object> toFields(RfqRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.title() != null) m.put("title", dto.title());
    if (dto.description() != null) m.put("description", dto.description());
    if (dto.industry() != null) m.put("industry", dto.industry());
    if (dto.currencyCode() != null) m.put("currencyCode", dto.currencyCode());
    if (dto.quotationSubmittionDeadline() != null)
      m.put("quotationSubmittionDeadline", dto.quotationSubmittionDeadline());
    if (dto.expectedDeliveryDate() != null)
      m.put("expectedDeliveryDate", dto.expectedDeliveryDate());
    if (dto.budgetAmount() != null) m.put("budgetAmount", dto.budgetAmount());
    if (dto.deliveryLocation() != null) m.put("deliveryLocation", dto.deliveryLocation());
    if (dto.termsAndConditions() != null) m.put("termsAndConditions", dto.termsAndConditions());
    if (dto.items() != null) m.put("items", dto.items().stream().map(RfqRequestMapper::toFields).toList());
    if (dto.version() != null) m.put("version", dto.version());
    return m;
  }

  public static Map<String, Object> toFields(PublishRfqRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.version() != null) m.put("version", dto.version());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }

  public static Map<String, Object> toFields(CancelRfqRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.version() != null) m.put("version", dto.version());
    if (dto.reason() != null) m.put("reason", dto.reason());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }

  public static Map<String, Object> toFields(RfqItemRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.itemName() != null) m.put("itemName", dto.itemName());
    if (dto.description() != null) m.put("description", dto.description());
    if (dto.quantity() != null) m.put("quantity", dto.quantity());
    if (dto.targetUnitPrice() != null) m.put("targetUnitPrice", dto.targetUnitPrice());
    if (dto.technicalSpecification() != null)
      m.put("technicalSpecification", dto.technicalSpecification());
    return m;
  }

  public static Map<String, Object> toFields(AuctionSyncRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.auctionId() != null) m.put("auctionId", dto.auctionId());
    if (dto.reason() != null) m.put("reason", dto.reason());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }
}
