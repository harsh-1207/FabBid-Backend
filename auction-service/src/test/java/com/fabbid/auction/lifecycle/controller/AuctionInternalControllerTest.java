package com.fabbid.auction.lifecycle.controller;

import com.fabbid.auction.bidding.dto.request.ParticipantRequest;
import com.fabbid.auction.lifecycle.service.AuctionInternalService;
import jakarta.validation.Valid;
import java.util.*;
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
class AuctionInternalControllerTest {
  private final AuctionInternalService service = mock(AuctionInternalService.class);
  private final AuctionInternalController controller = new AuctionInternalController(service);
  @Nested class PositiveTests {
    @Test void byRfq_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.byRfq(id)).thenReturn(expected);
      assertSame(expected, controller.byRfq(id));
      verify(service).byRfq(id);
    }

    @Test void snapshot_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.snapshot(id)).thenReturn(expected);
      assertSame(expected, controller.snapshot(id));
      verify(service).snapshot(id);
    }

    @Test void enroll_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      ParticipantRequest b = mock(ParticipantRequest.class);
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.enroll(id, action, b)).thenReturn(expected);
      assertSame(expected, controller.enroll(id, action, b));
      verify(service).enroll(id, action, b);
    }
  }
  @Nested class NegativeTests {
    @Test void byRfq_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.byRfq(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.byRfq(id)));
    }

    @Test void snapshot_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.snapshot(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.snapshot(id)));
    }

    @Test void enroll_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      ParticipantRequest b = mock(ParticipantRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.enroll(id, action, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.enroll(id, action, b)));
    }
  }
  @Nested class EdgeTests {
    @Test void byRfq_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/auction/by-rfq/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void snapshot_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/auction/snapshot/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void enroll_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/internal/v1/auction/not-a-uuid/enroll")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
