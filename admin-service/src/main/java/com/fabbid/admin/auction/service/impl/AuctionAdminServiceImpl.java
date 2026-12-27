package com.fabbid.admin.auction.service.impl;

import com.fabbid.admin.auction.dto.request.CancelAuctionRequest;
import com.fabbid.admin.auction.dto.request.UpdateAuctionRequest;
import com.fabbid.admin.auction.dto.response.AuctionBidResponse;
import com.fabbid.admin.auction.dto.response.AuctionDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionResponse;
import com.fabbid.admin.auction.dto.response.AuctionStandingResponse;
import com.fabbid.admin.auction.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.admin.auction.enums.AuctionStatus;
import com.fabbid.admin.auction.feign.AuctionClient;
import com.fabbid.admin.auction.service.AuctionAdminService;
import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.service.CompanyAccessService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class AuctionAdminServiceImpl implements AuctionAdminService {
  private final AuctionClient auctionClient;
  private final CompanyAccessService companyAccess;

  public AuctionAdminServiceImpl(AuctionClient auctionClient, CompanyAccessService companyAccess) {
    this.auctionClient = auctionClient;
    this.companyAccess = companyAccess;
  }

  @Override
  public PageResponse<AuctionResponse> list(UUID rfqId, AuctionStatus status, int page, int size) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminList(rfqId, status, page, size);
  }

  @Override
  public AuctionDetailsResponse detail(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminDetail(id);
  }

  @Override
  public ContentResponse<AuctionParticipantDetailsResponse> participants(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminParticipants(id);
  }

  @Override
  public ContentResponse<AuctionBidResponse> bids(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminBids(id);
  }

  @Override
  public AuctionStandingResponse leaderboard(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminLeaderboard(id);
  }

  @Override
  public ContentResponse<AuctionStatusHistoryResponse> history(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminHistory(id);
  }

  @Override
  public Map<String, Object> result(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminResult(id);
  }

  @Override
  public AuctionResponse update(UUID id, UpdateAuctionRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminUpdate(id, request);
  }

  @Override
  public AuctionResponse cancel(UUID id, CancelAuctionRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return auctionClient.auctionAdminCancel(id, request);
  }
}
