package com.fabbid.auction.bidding.controller;

import com.fabbid.auction.bidding.dto.mapper.BiddingResponseMapper;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.auction.bidding.dto.response.AuctionParticipantResponse;
import com.fabbid.auction.bidding.service.AuctionParticipantService;
import com.fabbid.auction.common.dto.response.ContentResponse;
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
class AuctionParticipantControllerTest {
  private final AuctionParticipantService service = mock(AuctionParticipantService.class);
  private final BiddingResponseMapper responseMapper = mock(BiddingResponseMapper.class);
  private final AuctionParticipantController controller = new AuctionParticipantController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void participants_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<AuctionParticipantDetailsResponse> expected = mock(ContentResponse.class);
      when(service.participants(id)).thenReturn(payload);
      when(responseMapper.toAuctionParticipantDetailsContent(payload)).thenReturn(expected);
      assertSame(expected, controller.participants(id));
      verify(responseMapper).toAuctionParticipantDetailsContent(payload);
      verify(service).participants(id);
    }

    @Test void join_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      AuctionParticipantResponse expected = mock(AuctionParticipantResponse.class);
      when(service.join(id)).thenReturn(payload);
      when(responseMapper.toAuctionParticipant(payload)).thenReturn(expected);
      assertSame(expected, controller.join(id));
      verify(responseMapper).toAuctionParticipant(payload);
      verify(service).join(id);
    }
  }
  @Nested class NegativeTests {
    @Test void participants_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.participants(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.participants(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void join_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.join(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.join(id)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void participants_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions/not-a-uuid/participants")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void join_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auctions/not-a-uuid/participants/me/join")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
