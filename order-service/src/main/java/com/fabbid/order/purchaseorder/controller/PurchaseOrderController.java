package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.purchaseorder.dto.mapper.PurchaseorderResponseMapper;
import com.fabbid.order.purchaseorder.dto.response.ContentResponse;
import com.fabbid.order.purchaseorder.dto.response.PageResponse;
import com.fabbid.order.purchaseorder.dto.response.PoItemResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderResponse;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class PurchaseOrderController {
  private final PurchaseOrderService service;
  private final PurchaseorderResponseMapper responseMapper;

  public PurchaseOrderController(PurchaseOrderService service, PurchaseorderResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/orders")
  public PageResponse<PurchaseOrderResponse> list(
      @RequestParam(required = false) OrderStatus status,
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return responseMapper.toPurchaseOrderPage(service.list(status, q, page, size));
  }

  @GetMapping("/api/v1/orders/{id}")
  public PurchaseOrderDetailsResponse order(@PathVariable UUID id) {
    return responseMapper.toPurchaseOrderDetails(service.order(id));
  }

  @GetMapping("/api/v1/orders/{id}/items")
  public ContentResponse<PoItemResponse> items(@PathVariable UUID id) {
    return responseMapper.toPoItemContent(service.items(id));
  }
}
