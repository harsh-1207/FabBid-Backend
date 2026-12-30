package com.fabbid.auction.lifecycle.service;

import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.FinalizeAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.ScheduleAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import java.util.*;

public interface AuctionService {
  Map<String, Object> create(ScheduleAuctionRequest request);

  Map<String, Object> list(UUID rfqId, AuctionStatus status, int page, int size);

  Map<String, Object> edit(UUID id, UpdateAuctionRequest request);

  Map<String, Object> cancel(UUID id, CancelAuctionRequest request);

  Map<String, Object> detail(UUID id);

  Map<String, Object> leaderboard(UUID id);

  Map<String, Object> result(UUID id);

  Map<String, Object> finalizeAuction(UUID id, FinalizeAuctionRequest request);

  Map<String, Object> purchaseOrder(UUID id);

  void tick();

  void checkRoom(Actor actor, UUID id);
}
