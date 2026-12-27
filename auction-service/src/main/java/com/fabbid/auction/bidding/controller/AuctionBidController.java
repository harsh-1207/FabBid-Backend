package com.fabbid.auction.bidding.controller;

import com.fabbid.auction.bidding.dto.mapper.BiddingResponseMapper;
import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.dto.response.AuctionBidResponse;
import com.fabbid.auction.bidding.dto.response.BidAcknowledgementResponse;
import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.common.dto.response.ContentResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuctionBidController {
  private final AuctionBidService service;

  private final BiddingResponseMapper responseMapper;

  public AuctionBidController(AuctionBidService service, BiddingResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PreAuthorize("hasRole('SUPPLIER')")
  @PostMapping("/api/v1/auctions/{id}/bids")
  public BidAcknowledgementResponse bid(
      @PathVariable UUID id, @RequestBody @Valid BidRequest b) {
    return responseMapper.toBidAcknowledgement(service.bid(id, b));
  }

  @GetMapping("/api/v1/auctions/{id}/bids")
  public ContentResponse<AuctionBidResponse> bidHistory(@PathVariable UUID id) {
    return responseMapper.toAuctionBidContent(service.bidHistory(id));
  }
}
