package com.fabbid.order.purchaseorder.service;

import com.fabbid.order.purchaseorder.dto.request.CreateOrderRequest;
import java.util.*;

public interface OrderInternalService {
  Map<String, Object> create(CreateOrderRequest request);

  Map<String, Object> lookup(String key, UUID id);
}
