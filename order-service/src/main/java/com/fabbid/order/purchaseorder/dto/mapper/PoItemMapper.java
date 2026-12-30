package com.fabbid.order.purchaseorder.dto.mapper;

import com.fabbid.order.purchaseorder.dto.response.PoItemResponse;
import com.fabbid.order.purchaseorder.entity.PoItem;
import java.util.*;

public final class PoItemMapper {
  private PoItemMapper() {}

  public static PoItemResponse toResponse(PoItem entity) {
    if (entity == null) return null;
    return new PoItemResponse(
        entity.id,
        entity.purchaseOrderId,
        entity.rfqItemId,
        entity.itemName,
        entity.description,
        entity.quantity,
        entity.unitPrice,
        entity.totalPrice);
  }

  public static Map<String, Object> toMap(PoItem entity) {
    PoItemResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("purchaseOrderId", dto.purchaseOrderId());
    m.put("rfqItemId", dto.rfqItemId());
    m.put("itemName", dto.itemName());
    m.put("description", dto.description());
    m.put("quantity", dto.quantity());
    m.put("unitPrice", dto.unitPrice());
    m.put("totalPrice", dto.totalPrice());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<PoItem> rows) {
    return rows.stream().map(PoItemMapper::toMap).toList();
  }
}
