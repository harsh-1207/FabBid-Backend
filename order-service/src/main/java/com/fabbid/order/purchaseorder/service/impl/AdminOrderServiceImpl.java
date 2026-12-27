package com.fabbid.order.purchaseorder.service.impl;

import com.fabbid.order.common.security.Actor;
import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import com.fabbid.order.fulfillment.service.ProductionTrackingService;
import com.fabbid.order.fulfillment.service.SupplierFeedbackService;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.service.AdminOrderService;
import com.fabbid.order.purchaseorder.service.OrderStatusHistoryService;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class AdminOrderServiceImpl implements AdminOrderService {
  private final PurchaseOrderService purchaseOrderService;
  private final ProductionTrackingService productionService;
  private final OrderStatusHistoryService historyService;
  private final SupplierFeedbackService feedbackService;

  public AdminOrderServiceImpl(
      PurchaseOrderService purchaseOrderService,
      ProductionTrackingService productionService,
      OrderStatusHistoryService historyService,
      SupplierFeedbackService feedbackService) {
    this.purchaseOrderService = purchaseOrderService;
    this.productionService = productionService;
    this.historyService = historyService;
    this.feedbackService = feedbackService;
  }

  @Override
  public Map<String, Object> list(OrderStatus status, String q, int page, int size) {
    Actor.current().role("ADMIN");
    return purchaseOrderService.list(status, q, page, size);
  }

  @Override
  public Map<String, Object> detail(UUID id) {
    Actor.current().role("ADMIN");
    return purchaseOrderService.order(id);
  }

  @Override
  public Map<String, Object> items(UUID id) {
    Actor.current().role("ADMIN");
    return purchaseOrderService.items(id);
  }

  @Override
  public Map<String, Object> history(UUID id) {
    Actor.current().role("ADMIN");
    return historyService.history(id);
  }

  @Override
  public Map<String, Object> production(UUID id) {
    Actor.current().role("ADMIN");
    return productionService.production(id);
  }

  @Override
  public Map<String, Object> feedback(UUID id) {
    Actor.current().role("ADMIN");
    return feedbackService.getFeedback(id);
  }

  @Override
  public Map<String, Object> moderate(UUID id, ModerateFeedbackRequest request) {
    Actor.current().role("ADMIN");
    return feedbackService.moderate(id, request);
  }
}
