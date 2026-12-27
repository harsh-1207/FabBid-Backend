package com.fabbid.admin.auction.feign;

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
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "auction-service", contextId = "adminAuctionClient", url = "${fabbid.gateway}")
public interface AuctionClient {
  @GetMapping("/api/v1/auction-administration/auctions")
  PageResponse<AuctionResponse> auctionAdminList(
      @RequestParam(value = "rfqId", required = false) UUID rfqId,
      @RequestParam(value = "status", required = false) AuctionStatus status,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size);

  @GetMapping("/api/v1/auction-administration/auctions/{id}")
  AuctionDetailsResponse auctionAdminDetail(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/auction-administration/auctions/{id}/participants")
  ContentResponse<AuctionParticipantDetailsResponse> auctionAdminParticipants(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/auction-administration/auctions/{id}/bids")
  ContentResponse<AuctionBidResponse> auctionAdminBids(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/auction-administration/auctions/{id}/leaderboard")
  AuctionStandingResponse auctionAdminLeaderboard(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/auction-administration/auctions/{id}/status-history")
  ContentResponse<AuctionStatusHistoryResponse> auctionAdminHistory(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/auction-administration/auctions/{id}/result")
  Map<String, Object> auctionAdminResult(@PathVariable("id") UUID id);

  @PutMapping("/api/v1/auction-administration/auctions/{id}")
  AuctionResponse auctionAdminUpdate(
      @PathVariable("id") UUID id,
      @RequestBody @Valid UpdateAuctionRequest request);

  @PostMapping("/api/v1/auction-administration/auctions/{id}/cancel")
  AuctionResponse auctionAdminCancel(
      @PathVariable("id") UUID id,
      @RequestBody @Valid CancelAuctionRequest request);
}
