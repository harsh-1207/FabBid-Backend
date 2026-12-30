package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.fulfillment.service.SupplierFeedbackService;
import com.fabbid.order.purchaseorder.dto.request.CreateOrderRequest;
import com.fabbid.order.purchaseorder.service.OrderInternalService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class OrderInternalController {
  private final OrderInternalService service;
  private final SupplierFeedbackService secondaryService;

  public OrderInternalController(
      OrderInternalService service, SupplierFeedbackService secondaryService) {
    this.service = service;
    this.secondaryService = secondaryService;
  }

  @PostMapping("/internal/v1/orders/from-auction")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> create(@RequestBody @Valid CreateOrderRequest b) {
    return service.create(b);
  }

  @GetMapping("/internal/v1/orders/{key:by-rfq|by-auction|snapshot}/{id}")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> lookup(@PathVariable String key, @PathVariable UUID id) {
    return service.lookup(key, id);
  }

  @GetMapping("/internal/v1/orders/rating/{id}")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> internalRating(@PathVariable UUID id) {
    return secondaryService.internalRating(id);
  }
}
