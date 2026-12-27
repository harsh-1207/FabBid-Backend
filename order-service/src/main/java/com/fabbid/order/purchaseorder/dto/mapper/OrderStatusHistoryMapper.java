package com.fabbid.order.purchaseorder.dto.mapper;

import com.fabbid.order.purchaseorder.dto.response.OrderStatusHistoryResponse;
import com.fabbid.order.purchaseorder.entity.OrderStatusHistory;
import java.util.*;

public final class OrderStatusHistoryMapper {
  private OrderStatusHistoryMapper() {}

  public static OrderStatusHistoryResponse toResponse(OrderStatusHistory entity) {
    if (entity == null) return null;
    return new OrderStatusHistoryResponse(
        entity.id,
        entity.purchaseOrderId,
        entity.previousStatus,
        entity.newStatus,
        entity.remarks,
        entity.changedBy,
        entity.changedAt);
  }

  public static Map<String, Object> toMap(OrderStatusHistory entity) {
    OrderStatusHistoryResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("purchaseOrderId", dto.purchaseOrderId());
    m.put("previousStatus", dto.previousStatus());
    m.put("newStatus", dto.newStatus());
    m.put("remarks", dto.remarks());
    m.put("changedBy", dto.changedBy());
    m.put("changedAt", dto.changedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<OrderStatusHistory> rows) {
    return rows.stream().map(OrderStatusHistoryMapper::toMap).toList();
  }
}
