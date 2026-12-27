package com.fabbid.order.purchaseorder.service;

import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import java.util.*;

public interface AdminOrderService {
  Map<String, Object> list(OrderStatus status, String q, int page, int size);

  Map<String, Object> detail(UUID id);

  Map<String, Object> items(UUID id);

  Map<String, Object> history(UUID id);

  Map<String, Object> production(UUID id);

  Map<String, Object> feedback(UUID id);

  Map<String, Object> moderate(UUID id, ModerateFeedbackRequest request);
}
