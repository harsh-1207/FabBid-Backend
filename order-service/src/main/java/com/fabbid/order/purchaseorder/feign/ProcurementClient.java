package com.fabbid.order.purchaseorder.feign;

import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "procurement-service",
    contextId = "orderProcurementClient",
    url = "${fabbid.gateway}")
public interface ProcurementClient {
  @GetMapping("/internal/v1/procurement/rfqs/{id}/snapshot")
  Map<String, Object> rfqSnapshot(@PathVariable("id") UUID id);

  @GetMapping("/internal/v1/procurement/rfqs/{id}/quotes")
  Map<String, Object> submittedQuotes(@PathVariable("id") UUID id);

  @PostMapping("/internal/v1/procurement/rfqs/{id}/{action}")
  Map<String, Object> syncAuction(
      @PathVariable("id") UUID id,
      @PathVariable("action") String action,
      @RequestBody Map<String, Object> request);
}
