package com.fabbid.auction.lifecycle.controller;

import com.fabbid.auction.bidding.dto.response.AuctionStandingResponse;
import com.fabbid.auction.lifecycle.dto.mapper.LifecycleResponseMapper;
import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.FinalizeAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.ScheduleAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import com.fabbid.auction.lifecycle.dto.response.AuctionDetailsResponse;
import com.fabbid.auction.lifecycle.dto.response.AuctionResponse;
import com.fabbid.auction.lifecycle.dto.response.PageResponse;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.service.AuctionService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuctionController {
  private final AuctionService service;
  private final LifecycleResponseMapper responseMapper;

  public AuctionController(AuctionService service, LifecycleResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PreAuthorize("hasRole('BUYER')")
  @PostMapping("/api/v1/auctions")
  public AuctionResponse create(@RequestBody @Valid ScheduleAuctionRequest b) {
    return responseMapper.toAuction(service.create(b));
  }

  @GetMapping("/api/v1/auctions")
  public PageResponse<AuctionResponse> list(
      @RequestParam(required = false) UUID rfqId,
      @RequestParam(required = false) AuctionStatus status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return responseMapper.toAuctionPage(service.list(rfqId, status, page, size));
  }

  @PreAuthorize("hasRole('BUYER')")
  @PutMapping("/api/v1/auctions/{id}")
  public AuctionResponse edit(
      @PathVariable UUID id, @RequestBody @Valid UpdateAuctionRequest b) {
    return responseMapper.toAuction(service.edit(id, b));
  }

  @PreAuthorize("hasRole('BUYER')")
  @PostMapping("/api/v1/auctions/{id}/cancel")
  public AuctionResponse cancel(
      @PathVariable UUID id, @RequestBody @Valid CancelAuctionRequest b) {
    return responseMapper.toAuction(service.cancel(id, b));
  }

  @GetMapping("/api/v1/auctions/{id}")
  public AuctionDetailsResponse detail(@PathVariable UUID id) {
    return responseMapper.toAuctionDetails(service.detail(id));
  }

  @GetMapping("/api/v1/auctions/{id}/leaderboard")
  public AuctionStandingResponse leaderboard(@PathVariable UUID id) {
    return responseMapper.toAuctionStanding(service.leaderboard(id));
  }

  @GetMapping("/api/v1/auctions/{id}/result")
  public Map<String, Object> result(@PathVariable UUID id) {
    return service.result(id);
  }

  @PreAuthorize("hasRole('BUYER')")
  @PostMapping("/api/v1/auctions/{id}/finalize")
  public Map<String, Object> finalizeAuction(
      @PathVariable UUID id,
      @RequestBody(required = false) @Valid FinalizeAuctionRequest b) {
    return service.finalizeAuction(id, b);
  }

  @GetMapping("/api/v1/auctions/{id}/purchase-order")
  public Map<String, Object> purchaseOrder(@PathVariable UUID id) {
    return service.purchaseOrder(id);
  }
}
