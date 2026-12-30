package com.fabbid.auction.lifecycle.dto.mapper;

import com.fabbid.auction.bidding.dto.response.AuctionBidResponse;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.auction.bidding.dto.response.AuctionStandingResponse;
import com.fabbid.auction.common.dto.response.ContentResponse;
import com.fabbid.auction.lifecycle.dto.response.AuctionDetailsResponse;
import com.fabbid.auction.lifecycle.dto.response.AuctionResponse;
import com.fabbid.auction.lifecycle.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.auction.lifecycle.dto.response.PageResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LifecycleResponseMapper {
  private final ObjectMapper mapper;

  public LifecycleResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public ContentResponse<AuctionBidResponse> toAuctionBidContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, AuctionBidResponse.class));
  }

  public ContentResponse<AuctionParticipantDetailsResponse> toAuctionParticipantDetailsContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, AuctionParticipantDetailsResponse.class));
  }

  public ContentResponse<AuctionStatusHistoryResponse> toAuctionStatusHistoryContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, AuctionStatusHistoryResponse.class));
  }

  public PageResponse<AuctionResponse> toAuctionPage(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(PageResponse.class, AuctionResponse.class));
  }

  public AuctionDetailsResponse toAuctionDetails(Map<String, Object> payload) {
    return mapper.convertValue(payload, AuctionDetailsResponse.class);
  }

  public AuctionResponse toAuction(Map<String, Object> payload) {
    return mapper.convertValue(payload, AuctionResponse.class);
  }

  public AuctionStandingResponse toAuctionStanding(Map<String, Object> payload) {
    return mapper.convertValue(payload, AuctionStandingResponse.class);
  }
}
