package com.fabbid.admin.auction.service;

import com.fabbid.admin.auction.dto.request.CancelAuctionRequest;
import com.fabbid.admin.auction.dto.request.UpdateAuctionRequest;
import com.fabbid.admin.auction.dto.response.AuctionBidResponse;
import com.fabbid.admin.auction.dto.response.AuctionDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionResponse;
import com.fabbid.admin.auction.dto.response.AuctionStandingResponse;
import com.fabbid.admin.auction.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.admin.auction.enums.AuctionStatus;
import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import java.util.*;

public interface AuctionAdminService {
  PageResponse<AuctionResponse> list(UUID rfqId, AuctionStatus status, int page, int size);

  AuctionDetailsResponse detail(UUID id);

  ContentResponse<AuctionParticipantDetailsResponse> participants(UUID id);

  ContentResponse<AuctionBidResponse> bids(UUID id);

  AuctionStandingResponse leaderboard(UUID id);

  ContentResponse<AuctionStatusHistoryResponse> history(UUID id);

  Map<String, Object> result(UUID id);

  AuctionResponse update(UUID id, UpdateAuctionRequest request);

  AuctionResponse cancel(UUID id, CancelAuctionRequest request);
}
