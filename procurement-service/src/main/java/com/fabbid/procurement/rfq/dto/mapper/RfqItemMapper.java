package com.fabbid.procurement.rfq.dto.mapper;

import com.fabbid.procurement.rfq.dto.request.RfqItemRequest;
import com.fabbid.procurement.rfq.dto.response.RfqItemResponse;
import com.fabbid.procurement.rfq.entity.RfqItem;
import java.util.*;

public final class RfqItemMapper {
  private RfqItemMapper() {}

  public static RfqItemResponse toResponse(RfqItem entity) {
    if (entity == null) return null;
    return new RfqItemResponse(
        entity.id,
        entity.rfqId,
        entity.itemName,
        entity.description,
        entity.quantity,
        entity.targetUnitPrice,
        entity.technicalSpecification,
        entity.createdAt,
        entity.updatedAt);
  }

  public static RfqItem toEntity(RfqItemRequest request) {
    RfqItem item = new RfqItem();
    item.itemName = request.itemName();
    item.description = request.description();
    item.quantity = request.quantity();
    item.targetUnitPrice = request.targetUnitPrice();
    item.technicalSpecification = request.technicalSpecification();
    return item;
  }

  public static Map<String, Object> toMap(RfqItem entity) {
    RfqItemResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("rfqId", dto.rfqId());
    m.put("itemName", dto.itemName());
    m.put("description", dto.description());
    m.put("quantity", dto.quantity());
    m.put("targetUnitPrice", dto.targetUnitPrice());
    m.put("technicalSpecification", dto.technicalSpecification());
    m.put("createdAt", dto.createdAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<RfqItem> rows) {
    return rows.stream().map(RfqItemMapper::toMap).toList();
  }
}
