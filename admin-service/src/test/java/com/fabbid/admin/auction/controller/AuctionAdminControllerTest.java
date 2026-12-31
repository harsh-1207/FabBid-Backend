package com.fabbid.admin.auction.controller;

import com.fabbid.admin.auction.dto.request.CancelAuctionRequest;
import com.fabbid.admin.auction.dto.request.UpdateAuctionRequest;
import com.fabbid.admin.auction.dto.response.AuctionBidResponse;
import com.fabbid.admin.auction.dto.response.AuctionDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionParticipantDetailsResponse;
import com.fabbid.admin.auction.dto.response.AuctionResponse;
import com.fabbid.admin.auction.dto.response.AuctionStandingResponse;
import com.fabbid.admin.auction.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.admin.auction.enums.AuctionStatus;
import com.fabbid.admin.auction.service.AuctionAdminService;
import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.admin.common.exception.ApiException;
import com.fabbid.admin.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class AuctionAdminControllerTest {
  private final AuctionAdminService service = mock(AuctionAdminService.class);
  private final AuctionAdminController controller = new AuctionAdminController(service);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      UUID rfqId = UUID.randomUUID();
      AuctionStatus status = AuctionStatus.values()[0];
      int page = 0;
      int size = 20;
      PageResponse<AuctionResponse> expected = mock(PageResponse.class);
      when(service.list(rfqId, status, page, size)).thenReturn(expected);
      assertSame(expected, controller.list(rfqId, status, page, size));
      verify(service).list(rfqId, status, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      AuctionDetailsResponse expected = mock(AuctionDetailsResponse.class);
      when(service.detail(id)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(service).detail(id);
    }

    @Test void participants_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<AuctionParticipantDetailsResponse> expected = mock(ContentResponse.class);
      when(service.participants(id)).thenReturn(expected);
      assertSame(expected, controller.participants(id));
      verify(service).participants(id);
    }

    @Test void bids_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<AuctionBidResponse> expected = mock(ContentResponse.class);
      when(service.bids(id)).thenReturn(expected);
      assertSame(expected, controller.bids(id));
      verify(service).bids(id);
    }

    @Test void leaderboard_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      AuctionStandingResponse expected = mock(AuctionStandingResponse.class);
      when(service.leaderboard(id)).thenReturn(expected);
      assertSame(expected, controller.leaderboard(id));
      verify(service).leaderboard(id);
    }

    @Test void history_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<AuctionStatusHistoryResponse> expected = mock(ContentResponse.class);
      when(service.history(id)).thenReturn(expected);
      assertSame(expected, controller.history(id));
      verify(service).history(id);
    }

    @Test void result_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.result(id)).thenReturn(expected);
      assertSame(expected, controller.result(id));
      verify(service).result(id);
    }

    @Test void update_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UpdateAuctionRequest request = mock(UpdateAuctionRequest.class);
      AuctionResponse expected = mock(AuctionResponse.class);
      when(service.update(id, request)).thenReturn(expected);
      assertSame(expected, controller.update(id, request));
      verify(service).update(id, request);
    }

    @Test void cancel_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      CancelAuctionRequest request = mock(CancelAuctionRequest.class);
      AuctionResponse expected = mock(AuctionResponse.class);
      when(service.cancel(id, request)).thenReturn(expected);
      assertSame(expected, controller.cancel(id, request));
      verify(service).cancel(id, request);
    }
  }
  @Nested class NegativeTests {
    @Test void list_propagatesBusinessRejection() throws Exception {
      UUID rfqId = UUID.randomUUID();
      AuctionStatus status = AuctionStatus.values()[0];
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.list(rfqId, status, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.list(rfqId, status, page, size)));
    }

    @Test void detail_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.detail(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.detail(id)));
    }

    @Test void participants_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.participants(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.participants(id)));
    }

    @Test void bids_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.bids(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.bids(id)));
    }

    @Test void leaderboard_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.leaderboard(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.leaderboard(id)));
    }

    @Test void history_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.history(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.history(id)));
    }

    @Test void result_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.result(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.result(id)));
    }

    @Test void update_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UpdateAuctionRequest request = mock(UpdateAuctionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.update(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.update(id, request)));
    }

    @Test void cancel_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      CancelAuctionRequest request = mock(CancelAuctionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.cancel(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.cancel(id, request)));
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/auctions").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/auctions/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void participants_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/auctions/not-a-uuid/participants")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void bids_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/auctions/not-a-uuid/bids")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void leaderboard_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/auctions/not-a-uuid/leaderboard")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void history_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/auctions/not-a-uuid/status-history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void result_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/auctions/not-a-uuid/result")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void update_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PUT, "/api/v1/admin/auctions/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void cancel_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/admin/auctions/not-a-uuid/cancel")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
