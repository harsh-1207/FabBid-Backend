package com.fabbid.order.fulfillment.controller;

import com.fabbid.order.fulfillment.dto.mapper.FulfillmentResponseMapper;
import com.fabbid.order.fulfillment.dto.response.ProductionResponse;
import com.fabbid.order.fulfillment.service.ProductionTrackingService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProductionTrackingController {
  private final ProductionTrackingService service;
  private final FulfillmentResponseMapper responseMapper;

  public ProductionTrackingController(
      ProductionTrackingService service, FulfillmentResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/orders/{id}/production")
  public ProductionResponse production(@PathVariable UUID id) {
    return responseMapper.toProduction(service.production(id));
  }
}
