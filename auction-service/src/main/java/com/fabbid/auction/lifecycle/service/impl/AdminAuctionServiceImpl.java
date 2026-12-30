package com.fabbid.auction.lifecycle.service.impl;

import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.bidding.service.AuctionParticipantService;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.service.AdminAuctionService;
import com.fabbid.auction.lifecycle.service.AuctionService;
import com.fabbid.auction.lifecycle.service.AuctionStatusHistoryService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class AdminAuctionServiceImpl implements AdminAuctionService {
  private final AuctionService auctionService;
  private final AuctionParticipantService participantService;
  private final AuctionBidService bidService;
  private final AuctionStatusHistoryService historyService;

  public AdminAuctionServiceImpl(
      AuctionService auctionService,
      AuctionParticipantService participantService,
      AuctionBidService bidService,
      AuctionStatusHistoryService historyService) {
    this.auctionService = auctionService;
    this.participantService = participantService;
    this.bidService = bidService;
    this.historyService = historyService;
  }

  @Override
  public Map<String, Object> list(UUID rfqId, AuctionStatus status, int page, int size) {
    Actor.current().role("ADMIN");
    return auctionService.list(rfqId, status, page, size);
  }

  @Override
  public Map<String, Object> detail(UUID id) {
    Actor.current().role("ADMIN");
    return auctionService.detail(id);
  }

  @Override
  public Map<String, Object> participants(UUID id) {
    Actor.current().role("ADMIN");
    return participantService.participants(id);
  }

  @Override
  public Map<String, Object> bids(UUID id) {
    Actor.current().role("ADMIN");
    return bidService.bidHistory(id);
  }

  @Override
  public Map<String, Object> leaderboard(UUID id) {
    Actor.current().role("ADMIN");
    return auctionService.leaderboard(id);
  }

  @Override
  public Map<String, Object> history(UUID id) {
    Actor.current().role("ADMIN");
    return historyService.history(id);
  }

  @Override
  public Map<String, Object> result(UUID id) {
    Actor.current().role("ADMIN");
    return auctionService.result(id);
  }

  @Override
  public Map<String, Object> update(UUID id, UpdateAuctionRequest request) {
    Actor.current().role("ADMIN");
    return auctionService.edit(id, request);
  }

  @Override
  public Map<String, Object> cancel(UUID id, CancelAuctionRequest request) {
    Actor.current().role("ADMIN");
    return auctionService.cancel(id, request);
  }
}
