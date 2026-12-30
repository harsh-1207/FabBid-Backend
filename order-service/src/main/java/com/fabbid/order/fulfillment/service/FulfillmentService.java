package com.fabbid.order.fulfillment.service;

import com.fabbid.order.fulfillment.dto.request.OrderActionRequest;
import java.util.*;

public interface FulfillmentService {
  Map<String, Object> action(UUID id, String action, OrderActionRequest request);

  void expire();
}
