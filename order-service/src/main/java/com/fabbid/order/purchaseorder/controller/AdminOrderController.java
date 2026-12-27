package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import com.fabbid.order.fulfillment.dto.response.FeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.ProductionResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierFeedbackResponse;
import com.fabbid.order.purchaseorder.dto.mapper.PurchaseorderResponseMapper;
import com.fabbid.order.purchaseorder.dto.response.ContentResponse;
import com.fabbid.order.purchaseorder.dto.response.OrderStatusHistoryResponse;
import com.fabbid.order.purchaseorder.dto.response.PageResponse;
import com.fabbid.order.purchaseorder.dto.response.PoItemResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderResponse;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.service.AdminOrderService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/order-administration/orders")
public class AdminOrderController {
  private final AdminOrderService service;
  private final PurchaseorderResponseMapper responseMapper;

  public AdminOrderController(AdminOrderService service, PurchaseorderResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<PurchaseOrderResponse> list(
      @RequestParam(value = "status", required = false) OrderStatus status,
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return responseMapper.toPurchaseOrderPage(service.list(status, q, page, size));
  }

  @GetMapping("/{id}")
  public PurchaseOrderDetailsResponse detail(@PathVariable("id") UUID id) {
    return responseMapper.toPurchaseOrderDetails(service.detail(id));
  }

  @GetMapping("/{id}/items")
  public ContentResponse<PoItemResponse> items(@PathVariable("id") UUID id) {
    return responseMapper.toPoItemContent(service.items(id));
  }

  @GetMapping("/{id}/history")
  public ContentResponse<OrderStatusHistoryResponse> history(@PathVariable("id") UUID id) {
    return responseMapper.toOrderStatusHistoryContent(service.history(id));
  }

  @GetMapping("/{id}/production")
  public ProductionResponse production(@PathVariable("id") UUID id) {
    return responseMapper.toProduction(service.production(id));
  }

  @GetMapping("/{id}/feedback")
  public FeedbackResponse feedback(@PathVariable("id") UUID id) {
    return responseMapper.toFeedback(service.feedback(id));
  }

  @PostMapping("/{id}/feedback/moderate")
  public SupplierFeedbackResponse moderate(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ModerateFeedbackRequest request) {
    return responseMapper.toSupplierFeedback(service.moderate(id, request));
  }
}
