package com.fabbid.auction.bidding.controller;

import com.fabbid.auction.bidding.dto.mapper.BiddingResponseMapper;
import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.dto.response.AuctionBidResponse;
import com.fabbid.auction.bidding.dto.response.BidAcknowledgementResponse;
import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.common.dto.response.ContentResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class AuctionBidControllerTest {
  private final AuctionBidService service = mock(AuctionBidService.class);
  private final BiddingResponseMapper responseMapper = mock(BiddingResponseMapper.class);
  private final AuctionBidController controller = new AuctionBidController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void bid_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      BidRequest b = mock(BidRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      BidAcknowledgementResponse expected = mock(BidAcknowledgementResponse.class);
      when(service.bid(id, b)).thenReturn(payload);
      when(responseMapper.toBidAcknowledgement(payload)).thenReturn(expected);
      assertSame(expected, controller.bid(id, b));
      verify(responseMapper).toBidAcknowledgement(payload);
      verify(service).bid(id, b);
    }

    @Test void bidHistory_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<AuctionBidResponse> expected = mock(ContentResponse.class);
      when(service.bidHistory(id)).thenReturn(payload);
      when(responseMapper.toAuctionBidContent(payload)).thenReturn(expected);
      assertSame(expected, controller.bidHistory(id));
      verify(responseMapper).toAuctionBidContent(payload);
      verify(service).bidHistory(id);
    }
  }
  @Nested class NegativeTests {
    @Test void bid_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      BidRequest b = mock(BidRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.bid(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.bid(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void bidHistory_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.bidHistory(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.bidHistory(id)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void bid_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auctions/not-a-uuid/bids")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void bidHistory_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions/not-a-uuid/bids")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
