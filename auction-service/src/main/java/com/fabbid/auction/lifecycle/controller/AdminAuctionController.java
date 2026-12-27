package com.fabbid.auction.lifecycle.controller;

import com.fabbid.auction.bidding.dto.response.AuctionBidResponse;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.auction.bidding.dto.response.AuctionStandingResponse;
import com.fabbid.auction.common.dto.response.ContentResponse;
import com.fabbid.auction.lifecycle.dto.mapper.LifecycleResponseMapper;
import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import com.fabbid.auction.lifecycle.dto.response.AuctionDetailsResponse;
import com.fabbid.auction.lifecycle.dto.response.AuctionResponse;
import com.fabbid.auction.lifecycle.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.auction.lifecycle.dto.response.PageResponse;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.service.AdminAuctionService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/auction-administration/auctions")
public class AdminAuctionController {
  private final AdminAuctionService service;
  private final LifecycleResponseMapper responseMapper;

  public AdminAuctionController(AdminAuctionService service, LifecycleResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<AuctionResponse> list(
      @RequestParam(value = "rfqId", required = false) UUID rfqId,
      @RequestParam(value = "status", required = false) AuctionStatus status,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return responseMapper.toAuctionPage(service.list(rfqId, status, page, size));
  }

  @GetMapping("/{id}")
  public AuctionDetailsResponse detail(@PathVariable("id") UUID id) {
    return responseMapper.toAuctionDetails(service.detail(id));
  }

  @GetMapping("/{id}/participants")
  public ContentResponse<AuctionParticipantDetailsResponse> participants(
      @PathVariable("id") UUID id) {
    return responseMapper.toAuctionParticipantDetailsContent(service.participants(id));
  }

  @GetMapping("/{id}/bids")
  public ContentResponse<AuctionBidResponse> bids(@PathVariable("id") UUID id) {
    return responseMapper.toAuctionBidContent(service.bids(id));
  }

  @GetMapping("/{id}/leaderboard")
  public AuctionStandingResponse leaderboard(@PathVariable("id") UUID id) {
    return responseMapper.toAuctionStanding(service.leaderboard(id));
  }

  @GetMapping("/{id}/status-history")
  public ContentResponse<AuctionStatusHistoryResponse> history(@PathVariable("id") UUID id) {
    return responseMapper.toAuctionStatusHistoryContent(service.history(id));
  }

  @GetMapping("/{id}/result")
  public Map<String, Object> result(@PathVariable("id") UUID id) {
    return service.result(id);
  }

  @PutMapping("/{id}")
  public AuctionResponse update(
      @PathVariable("id") UUID id,
      @RequestBody @Valid UpdateAuctionRequest request) {
    return responseMapper.toAuction(service.update(id, request));
  }

  @PostMapping("/{id}/cancel")
  public AuctionResponse cancel(
      @PathVariable("id") UUID id,
      @RequestBody @Valid CancelAuctionRequest request) {
    return responseMapper.toAuction(service.cancel(id, request));
  }
}
