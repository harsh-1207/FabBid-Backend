package com.fabbid.auction.bidding.controller;

import com.fabbid.auction.bidding.dto.mapper.BiddingResponseMapper;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantResponse;
import com.fabbid.auction.bidding.service.AuctionParticipantService;
import com.fabbid.auction.common.dto.response.ContentResponse;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuctionParticipantController {
  private final AuctionParticipantService service;

  private final BiddingResponseMapper responseMapper;

  public AuctionParticipantController(
      AuctionParticipantService service, BiddingResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/auctions/{id}/participants")
  public ContentResponse<AuctionParticipantDetailsResponse> participants(@PathVariable UUID id) {
    return responseMapper.toAuctionParticipantDetailsContent(service.participants(id));
  }

  @PreAuthorize("hasRole('SUPPLIER')")
  @PostMapping("/api/v1/auctions/{id}/participants/me/join")
  public AuctionParticipantResponse join(@PathVariable UUID id) {
    return responseMapper.toAuctionParticipant(service.join(id));
  }
}
