package com.fabbid.procurement.common.feign;

import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "order-service",
    contextId = "procurementOrderClient",
    url = "${fabbid.gateway}")
public interface OrderClient {
  @GetMapping("/internal/v1/orders/by-auction/{id}")
  Map<String, Object> byAuction(@PathVariable("id") UUID id);

  @GetMapping("/internal/v1/orders/rating/{id}")
  Map<String, Object> rating(@PathVariable("id") UUID id);

  @PostMapping("/internal/v1/orders/from-auction")
  Map<String, Object> createFromAuction(@RequestBody Map<String, Object> request);
}
