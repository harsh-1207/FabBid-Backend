package com.fabbid.auction.lifecycle.service;

import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import java.util.*;

public interface AdminAuctionService {
  Map<String, Object> list(UUID rfqId, AuctionStatus status, int page, int size);

  Map<String, Object> detail(UUID id);

  Map<String, Object> participants(UUID id);

  Map<String, Object> bids(UUID id);

  Map<String, Object> leaderboard(UUID id);

  Map<String, Object> history(UUID id);

  Map<String, Object> result(UUID id);

  Map<String, Object> update(UUID id, UpdateAuctionRequest request);

  Map<String, Object> cancel(UUID id, CancelAuctionRequest request);
}
