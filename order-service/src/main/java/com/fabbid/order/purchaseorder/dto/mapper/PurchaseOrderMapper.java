package com.fabbid.order.purchaseorder.dto.mapper;

import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderResponse;
import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import java.util.*;

public final class PurchaseOrderMapper {
  private PurchaseOrderMapper() {}

  public static PurchaseOrderResponse toResponse(PurchaseOrder entity) {
    if (entity == null) return null;
    return new PurchaseOrderResponse(
        entity.id,
        entity.poNumber,
        entity.buyerCompanyId,
        entity.supplierCompanyId,
        entity.rfqId,
        entity.quotationId,
        entity.auctionId,
        entity.orderDate,
        entity.expectedDeliveryDate,
        entity.deliveryAddress,
        entity.totalValue,
        entity.currencyCode,
        entity.orderStatus,
        entity.version,
        entity.createdAt,
        entity.updatedAt);
  }

  public static Map<String, Object> toMap(PurchaseOrder entity) {
    PurchaseOrderResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("poNumber", dto.poNumber());
    m.put("buyerCompanyId", dto.buyerCompanyId());
    m.put("supplierCompanyId", dto.supplierCompanyId());
    m.put("rfqId", dto.rfqId());
    m.put("quotationId", dto.quotationId());
    m.put("auctionId", dto.auctionId());
    m.put("orderDate", dto.orderDate());
    m.put("expectedDeliveryDate", dto.expectedDeliveryDate());
    m.put("deliveryAddress", dto.deliveryAddress());
    m.put("totalValue", dto.totalValue());
    m.put("currencyCode", dto.currencyCode());
    m.put("orderStatus", dto.orderStatus());
    m.put("version", dto.version());
    m.put("createdAt", dto.createdAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<PurchaseOrder> rows) {
    return rows.stream().map(PurchaseOrderMapper::toMap).toList();
  }
}
