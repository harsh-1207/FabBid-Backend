package com.fabbid.auction.bidding.dto.mapper;

import com.fabbid.auction.bidding.dto.response.AuctionBidResponse;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantResponse;
import com.fabbid.auction.bidding.dto.response.BidAcknowledgementResponse;
import com.fabbid.auction.common.dto.response.ContentResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class BiddingResponseMapper {
  private final ObjectMapper mapper;

  public BiddingResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public ContentResponse<AuctionBidResponse> toAuctionBidContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, AuctionBidResponse.class));
  }

  public ContentResponse<AuctionParticipantDetailsResponse> toAuctionParticipantDetailsContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, AuctionParticipantDetailsResponse.class));
  }

  public AuctionParticipantResponse toAuctionParticipant(Map<String, Object> payload) {
    return mapper.convertValue(payload, AuctionParticipantResponse.class);
  }

  public BidAcknowledgementResponse toBidAcknowledgement(Map<String, Object> payload) {
    return mapper.convertValue(payload, BidAcknowledgementResponse.class);
  }
}
