package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.purchaseorder.dto.mapper.PurchaseorderResponseMapper;
import com.fabbid.order.purchaseorder.dto.response.ContentResponse;
import com.fabbid.order.purchaseorder.dto.response.OrderStatusHistoryResponse;
import com.fabbid.order.purchaseorder.service.OrderStatusHistoryService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class OrderStatusHistoryController {
  private final OrderStatusHistoryService service;
  private final PurchaseorderResponseMapper responseMapper;

  public OrderStatusHistoryController(
      OrderStatusHistoryService service, PurchaseorderResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/orders/{id}/history")
  public ContentResponse<OrderStatusHistoryResponse> history(@PathVariable UUID id) {
    return responseMapper.toOrderStatusHistoryContent(service.history(id));
  }
}
