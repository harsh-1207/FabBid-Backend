package com.fabbid.auction.lifecycle.controller;

import com.fabbid.auction.bidding.dto.request.ParticipantRequest;
import com.fabbid.auction.lifecycle.service.AuctionInternalService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuctionInternalController {
  private final AuctionInternalService service;

  public AuctionInternalController(AuctionInternalService service) {
    this.service = service;
  }

  @GetMapping("/internal/v1/auction/by-rfq/{id}")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> byRfq(@PathVariable UUID id) {
    return service.byRfq(id);
  }

  @GetMapping("/internal/v1/auction/snapshot/{id}")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> snapshot(@PathVariable UUID id) {
    return service.snapshot(id);
  }

  @PostMapping("/internal/v1/auction/{id}/{action:enroll|unenroll}")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> enroll(
      @PathVariable UUID id,
      @PathVariable String action,
      @RequestBody @Valid ParticipantRequest b) {
    return service.enroll(id, action, b);
  }
}
