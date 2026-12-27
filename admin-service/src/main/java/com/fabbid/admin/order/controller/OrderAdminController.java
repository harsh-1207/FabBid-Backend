package com.fabbid.admin.order.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.order.dto.request.ModerateFeedbackRequest;
import com.fabbid.admin.order.dto.response.FeedbackResponse;
import com.fabbid.admin.order.dto.response.OrderStatusHistoryResponse;
import com.fabbid.admin.order.dto.response.PoItemResponse;
import com.fabbid.admin.order.dto.response.ProductionResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderResponse;
import com.fabbid.admin.order.dto.response.SupplierFeedbackResponse;
import com.fabbid.admin.order.enums.OrderStatus;
import com.fabbid.admin.order.service.OrderAdminService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/admin/orders")
public class OrderAdminController {
  private final OrderAdminService service;

  public OrderAdminController(OrderAdminService service) {
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<PurchaseOrderResponse> list(
      @RequestParam(value = "status", required = false) OrderStatus status,
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return service.list(status, q, page, size);
  }

  @GetMapping("/{id}")
  public PurchaseOrderDetailsResponse detail(@PathVariable("id") UUID id) {
    return service.detail(id);
  }

  @GetMapping("/{id}/items")
  public ContentResponse<PoItemResponse> items(@PathVariable("id") UUID id) {
    return service.items(id);
  }

  @GetMapping("/{id}/history")
  public ContentResponse<OrderStatusHistoryResponse> history(@PathVariable("id") UUID id) {
    return service.history(id);
  }

  @GetMapping("/{id}/production")
  public ProductionResponse production(@PathVariable("id") UUID id) {
    return service.production(id);
  }

  @GetMapping("/{id}/feedback")
  public FeedbackResponse feedback(@PathVariable("id") UUID id) {
    return service.feedback(id);
  }

  @PostMapping("/{id}/feedback/moderate")
  public SupplierFeedbackResponse moderate(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ModerateFeedbackRequest request) {
    return service.moderate(id, request);
  }
}
