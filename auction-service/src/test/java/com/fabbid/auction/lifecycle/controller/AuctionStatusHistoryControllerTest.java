package com.fabbid.auction.lifecycle.controller;

import com.fabbid.auction.common.dto.response.ContentResponse;
import com.fabbid.auction.lifecycle.dto.mapper.LifecycleResponseMapper;
import com.fabbid.auction.lifecycle.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.auction.lifecycle.service.AuctionStatusHistoryService;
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
class AuctionStatusHistoryControllerTest {
  private final AuctionStatusHistoryService service = mock(AuctionStatusHistoryService.class);
  private final LifecycleResponseMapper responseMapper = mock(LifecycleResponseMapper.class);
  private final AuctionStatusHistoryController controller = new AuctionStatusHistoryController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void history_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<AuctionStatusHistoryResponse> expected = mock(ContentResponse.class);
      when(service.history(id)).thenReturn(payload);
      when(responseMapper.toAuctionStatusHistoryContent(payload)).thenReturn(expected);
      assertSame(expected, controller.history(id));
      verify(responseMapper).toAuctionStatusHistoryContent(payload);
      verify(service).history(id);
    }
  }
  @Nested class NegativeTests {
    @Test void history_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.history(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.history(id)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void history_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/auctions/not-a-uuid/status-history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
