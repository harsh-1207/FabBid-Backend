package com.fabbid.auction.common.feign;

import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "identity-service",
    contextId = "auctionIdentityClient",
    url = "${fabbid.gateway}")
public interface IdentityClient {
  @GetMapping("/internal/v1/identity/companies/{id}/eligibility")
  Map<String, Object> eligibility(@PathVariable("id") UUID id);

  @GetMapping("/internal/v1/identity/matching-suppliers")
  Map<String, Object> matching(@RequestParam("industry") String industry);

  @PostMapping("/internal/v1/identity/notifications")
  Map<String, Object> notifyCompany(@RequestBody Map<String, Object> request);
}
