package com.fabbid.order.fulfillment.controller;

import com.fabbid.order.fulfillment.dto.mapper.FulfillmentResponseMapper;
import com.fabbid.order.fulfillment.dto.request.OrderActionRequest;
import com.fabbid.order.fulfillment.service.FulfillmentService;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class FulfillmentController {
  private final FulfillmentService service;
  private final FulfillmentResponseMapper responseMapper;

  public FulfillmentController(FulfillmentService service, FulfillmentResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PostMapping(
      "/api/v1/orders/{id}/{action:accept|reject|cancel|start-production|ready-for-dispatch|dispatch|confirm-delivery}")
  public PurchaseOrderDetailsResponse action(
      @PathVariable UUID id,
      @PathVariable String action,
      @RequestBody(required = false) @Valid OrderActionRequest b) {
    return responseMapper.toPurchaseOrderDetails(service.action(id, action, b));
  }
}
