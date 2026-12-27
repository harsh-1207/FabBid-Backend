package com.fabbid.admin.auction.controller;

import com.fabbid.admin.auction.dto.request.CancelAuctionRequest;
import com.fabbid.admin.auction.dto.request.UpdateAuctionRequest;
import com.fabbid.admin.auction.dto.response.AuctionBidResponse;
import com.fabbid.admin.auction.dto.response.AuctionDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionResponse;
import com.fabbid.admin.auction.dto.response.AuctionStandingResponse;
import com.fabbid.admin.auction.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.admin.auction.enums.AuctionStatus;
import com.fabbid.admin.auction.service.AuctionAdminService;
import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/admin/auctions")
public class AuctionAdminController {
  private final AuctionAdminService service;

  public AuctionAdminController(AuctionAdminService service) {
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<AuctionResponse> list(
      @RequestParam(value = "rfqId", required = false) UUID rfqId,
      @RequestParam(value = "status", required = false) AuctionStatus status,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return service.list(rfqId, status, page, size);
  }

  @GetMapping("/{id}")
  public AuctionDetailsResponse detail(@PathVariable("id") UUID id) {
    return service.detail(id);
  }

  @GetMapping("/{id}/participants")
  public ContentResponse<AuctionParticipantDetailsResponse> participants(
      @PathVariable("id") UUID id) {
    return service.participants(id);
  }

  @GetMapping("/{id}/bids")
  public ContentResponse<AuctionBidResponse> bids(@PathVariable("id") UUID id) {
    return service.bids(id);
  }

  @GetMapping("/{id}/leaderboard")
  public AuctionStandingResponse leaderboard(@PathVariable("id") UUID id) {
    return service.leaderboard(id);
  }

  @GetMapping("/{id}/status-history")
  public ContentResponse<AuctionStatusHistoryResponse> history(@PathVariable("id") UUID id) {
    return service.history(id);
  }

  @GetMapping("/{id}/result")
  public Map<String, Object> result(@PathVariable("id") UUID id) {
    return service.result(id);
  }

  @PutMapping("/{id}")
  public AuctionResponse update(
      @PathVariable("id") UUID id,
      @RequestBody @Valid UpdateAuctionRequest request) {
    return service.update(id, request);
  }

  @PostMapping("/{id}/cancel")
  public AuctionResponse cancel(
      @PathVariable("id") UUID id,
      @RequestBody @Valid CancelAuctionRequest request) {
    return service.cancel(id, request);
  }
}
