package com.fabbid.auction.bidding.controller;

import com.fabbid.auction.bidding.dto.mapper.BiddingRequestMapper;
import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.common.util.ApiPayload;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.*;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

@Controller
public class AuctionWebSocketController {
  private final AuctionBidService auction;

  public AuctionWebSocketController(AuctionBidService auction) {
    this.auction = auction;
  }

  @MessageMapping("/auctions/{id}/bid")
  @SendToUser(value = "/queue/auction-acks", broadcast = false)
  public Map<String, Object> bid(
      @DestinationVariable UUID id,
      @Payload @Valid BidRequest request,
      Principal principal) {
    if (!(principal instanceof Actor a)) throw ApiException.forbidden();
    try {
      return auction.bidFor(a, id, BiddingRequestMapper.toFields(request));
    } catch (ApiException e) {
      return ApiPayload.map(
          "auctionId",
          id,
          "accepted",
          false,
          "idempotencyKey",
          request.idempotencyKey(),
          "rejectionReason",
          e.getMessage());
    }
  }
}
