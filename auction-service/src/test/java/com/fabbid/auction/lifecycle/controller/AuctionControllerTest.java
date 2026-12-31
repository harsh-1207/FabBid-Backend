package com.fabbid.auction.lifecycle.controller;

import com.fabbid.auction.bidding.dto.response.AuctionStandingResponse;
import com.fabbid.auction.lifecycle.dto.mapper.LifecycleResponseMapper;
import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.FinalizeAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.ScheduleAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import com.fabbid.auction.lifecycle.dto.response.AuctionDetailsResponse;
import com.fabbid.auction.lifecycle.dto.response.AuctionResponse;
import com.fabbid.auction.lifecycle.dto.response.PageResponse;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.service.AuctionService;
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
class AuctionControllerTest {
  private final AuctionService service = mock(AuctionService.class);
  private final LifecycleResponseMapper responseMapper = mock(LifecycleResponseMapper.class);
  private final AuctionController controller = new AuctionController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void create_delegatesAndReturnsResponse() throws Exception {
      ScheduleAuctionRequest b = mock(ScheduleAuctionRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      AuctionResponse expected = mock(AuctionResponse.class);
      when(service.create(b)).thenReturn(payload);
      when(responseMapper.toAuction(payload)).thenReturn(expected);
      assertSame(expected, controller.create(b));
      verify(responseMapper).toAuction(payload);
      verify(service).create(b);
    }

    @Test void list_delegatesAndReturnsResponse() throws Exception {
      UUID rfqId = UUID.randomUUID();
      AuctionStatus status = AuctionStatus.values()[0];
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<AuctionResponse> expected = mock(PageResponse.class);
      when(service.list(rfqId, status, page, size)).thenReturn(payload);
      when(responseMapper.toAuctionPage(payload)).thenReturn(expected);
      assertSame(expected, controller.list(rfqId, status, page, size));
      verify(responseMapper).toAuctionPage(payload);
      verify(service).list(rfqId, status, page, size);
    }

    @Test void edit_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UpdateAuctionRequest b = mock(UpdateAuctionRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      AuctionResponse expected = mock(AuctionResponse.class);
      when(service.edit(id, b)).thenReturn(payload);
      when(responseMapper.toAuction(payload)).thenReturn(expected);
      assertSame(expected, controller.edit(id, b));
      verify(responseMapper).toAuction(payload);
      verify(service).edit(id, b);
    }

    @Test void cancel_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      CancelAuctionRequest b = mock(CancelAuctionRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      AuctionResponse expected = mock(AuctionResponse.class);
      when(service.cancel(id, b)).thenReturn(payload);
      when(responseMapper.toAuction(payload)).thenReturn(expected);
      assertSame(expected, controller.cancel(id, b));
      verify(responseMapper).toAuction(payload);
      verify(service).cancel(id, b);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      AuctionDetailsResponse expected = mock(AuctionDetailsResponse.class);
      when(service.detail(id)).thenReturn(payload);
      when(responseMapper.toAuctionDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(responseMapper).toAuctionDetails(payload);
      verify(service).detail(id);
    }

    @Test void leaderboard_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      AuctionStandingResponse expected = mock(AuctionStandingResponse.class);
      when(service.leaderboard(id)).thenReturn(payload);
      when(responseMapper.toAuctionStanding(payload)).thenReturn(expected);
      assertSame(expected, controller.leaderboard(id));
      verify(responseMapper).toAuctionStanding(payload);
      verify(service).leaderboard(id);
    }

    @Test void result_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.result(id)).thenReturn(expected);
      assertSame(expected, controller.result(id));
      verify(service).result(id);
    }

    @Test void finalizeAuction_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      FinalizeAuctionRequest b = mock(FinalizeAuctionRequest.class);
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.finalizeAuction(id, b)).thenReturn(expected);
      assertSame(expected, controller.finalizeAuction(id, b));
      verify(service).finalizeAuction(id, b);
    }

    @Test void purchaseOrder_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.purchaseOrder(id)).thenReturn(expected);
      assertSame(expected, controller.purchaseOrder(id));
      verify(service).purchaseOrder(id);
    }
  }
  @Nested class NegativeTests {
    @Test void create_propagatesBusinessRejection() throws Exception {
      ScheduleAuctionRequest b = mock(ScheduleAuctionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.create(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.create(b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void list_propagatesBusinessRejection() throws Exception {
      UUID rfqId = UUID.randomUUID();
      AuctionStatus status = AuctionStatus.values()[0];
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.list(rfqId, status, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.list(rfqId, status, page, size)));
      verifyNoInteractions(responseMapper);
    }

    @Test void edit_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UpdateAuctionRequest b = mock(UpdateAuctionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.edit(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.edit(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void cancel_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      CancelAuctionRequest b = mock(CancelAuctionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.cancel(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.cancel(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void detail_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.detail(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.detail(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void leaderboard_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.leaderboard(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.leaderboard(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void result_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.result(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.result(id)));
    }

    @Test void finalizeAuction_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      FinalizeAuctionRequest b = mock(FinalizeAuctionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.finalizeAuction(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.finalizeAuction(id, b)));
    }

    @Test void purchaseOrder_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.purchaseOrder(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.purchaseOrder(id)));
    }
  }
  @Nested class EdgeTests {
    @Test void create_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auctions")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void edit_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PUT, "/api/v1/auctions/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void cancel_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auctions/not-a-uuid/cancel")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void leaderboard_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions/not-a-uuid/leaderboard")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void result_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions/not-a-uuid/result")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void finalizeAuction_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auctions/not-a-uuid/finalize")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void purchaseOrder_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions/not-a-uuid/purchase-order")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
