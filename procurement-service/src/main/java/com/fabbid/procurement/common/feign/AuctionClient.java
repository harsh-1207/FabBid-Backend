package com.fabbid.procurement.common.feign;

import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "auction-service",
    contextId = "procurementAuctionClient",
    url = "${fabbid.gateway}")
public interface AuctionClient {
  @GetMapping("/internal/v1/auction/by-rfq/{id}")
  Map<String, Object> byRfq(@PathVariable("id") UUID id);

  @GetMapping("/internal/v1/auction/snapshot/{id}")
  Map<String, Object> snapshot(@PathVariable("id") UUID id);

  @PostMapping("/internal/v1/auction/{id}/{action}")
  Map<String, Object> updateParticipant(
      @PathVariable("id") UUID id,
      @PathVariable("action") String action,
      @RequestBody Map<String, Object> request);
}
