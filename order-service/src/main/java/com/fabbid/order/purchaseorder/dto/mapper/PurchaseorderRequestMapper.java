package com.fabbid.order.purchaseorder.dto.mapper;

import com.fabbid.order.purchaseorder.dto.request.CreateOrderRequest;
import java.util.*;

public final class PurchaseorderRequestMapper {
  private PurchaseorderRequestMapper() {}

  public static Map<String, Object> toFields(CreateOrderRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.auctionId() != null) m.put("auctionId", dto.auctionId());
    if (dto.buyerCompanyId() != null) m.put("buyerCompanyId", dto.buyerCompanyId());
    if (dto.deliveryAddress() != null) m.put("deliveryAddress", dto.deliveryAddress());
    if (dto.expectedDeliveryDate() != null)
      m.put("expectedDeliveryDate", dto.expectedDeliveryDate());
    return m;
  }
}
