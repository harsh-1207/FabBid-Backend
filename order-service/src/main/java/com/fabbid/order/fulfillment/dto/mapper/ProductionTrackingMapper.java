package com.fabbid.order.fulfillment.dto.mapper;

import com.fabbid.order.fulfillment.dto.response.ProductionTrackingResponse;
import com.fabbid.order.fulfillment.entity.ProductionTracking;
import java.util.*;

public final class ProductionTrackingMapper {
  private ProductionTrackingMapper() {}

  public static ProductionTrackingResponse toResponse(ProductionTracking entity) {
    if (entity == null) return null;
    return new ProductionTrackingResponse(
        entity.id,
        entity.purchaseOrderId,
        entity.productionStatus,
        entity.expectedCompletionDate,
        entity.actualCompletionDate,
        entity.remarks,
        entity.createdAt,
        entity.updatedAt);
  }

  public static Map<String, Object> toMap(ProductionTracking entity) {
    ProductionTrackingResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("purchaseOrderId", dto.purchaseOrderId());
    m.put("productionStatus", dto.productionStatus());
    m.put("expectedCompletionDate", dto.expectedCompletionDate());
    m.put("actualCompletionDate", dto.actualCompletionDate());
    m.put("remarks", dto.remarks());
    m.put("createdAt", dto.createdAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<ProductionTracking> rows) {
    return rows.stream().map(ProductionTrackingMapper::toMap).toList();
  }
}
