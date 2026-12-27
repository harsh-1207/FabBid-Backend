package com.fabbid.order.purchaseorder.service;

import java.util.*;

public interface OrderStatusHistoryService {
  Map<String, Object> history(UUID id);
}
