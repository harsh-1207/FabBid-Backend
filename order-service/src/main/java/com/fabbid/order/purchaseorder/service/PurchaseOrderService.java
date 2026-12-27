package com.fabbid.order.purchaseorder.service;

import static com.fabbid.order.common.exception.ApiException.*;

import com.fabbid.order.common.security.Actor;
import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import java.math.*;
import java.util.*;

public interface PurchaseOrderService {
  Map<String, Object> list(OrderStatus status, String q, int page, int size);

  Map<String, Object> order(UUID id);

  Map<String, Object> items(UUID id);

  Map<String, Object> detail(PurchaseOrder po);

  PurchaseOrder own(UUID id, Actor a, boolean lock);

  void transition(PurchaseOrder po, OrderStatus next, UUID actor, String remarks);
}
