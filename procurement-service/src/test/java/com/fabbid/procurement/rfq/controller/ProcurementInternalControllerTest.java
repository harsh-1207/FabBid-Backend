package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.rfq.dto.request.AuctionSyncRequest;
import com.fabbid.procurement.rfq.service.ProcurementInternalService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class ProcurementInternalControllerTest {
  private final ProcurementInternalService service = mock(ProcurementInternalService.class);
  private final ProcurementInternalController controller = new ProcurementInternalController(service);
  @Nested class PositiveTests {
    @Test void snapshot_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.snapshot(id)).thenReturn(expected);
      assertSame(expected, controller.snapshot(id));
      verify(service).snapshot(id);
    }

    @Test void snapshotQuotes_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.snapshotQuotes(id)).thenReturn(expected);
      assertSame(expected, controller.snapshotQuotes(id));
      verify(service).snapshotQuotes(id);
    }

    @Test void sync_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      AuctionSyncRequest b = mock(AuctionSyncRequest.class);
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.sync(id, action, b)).thenReturn(expected);
      assertSame(expected, controller.sync(id, action, b));
      verify(service).sync(id, action, b);
    }
  }
  @Nested class NegativeTests {
    @Test void snapshot_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.snapshot(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.snapshot(id)));
    }

    @Test void snapshotQuotes_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.snapshotQuotes(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.snapshotQuotes(id)));
    }

    @Test void sync_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      AuctionSyncRequest b = mock(AuctionSyncRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.sync(id, action, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.sync(id, action, b)));
    }
  }
  @Nested class EdgeTests {
    @Test void snapshot_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/procurement/rfqs/not-a-uuid/snapshot")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void snapshotQuotes_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/procurement/rfqs/not-a-uuid/quotes")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void sync_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/internal/v1/procurement/rfqs/not-a-uuid/open")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
