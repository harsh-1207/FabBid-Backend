package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.procurement.rfq.service.RfqStatusHistoryService;
import java.util.*;
import org.springframework.web.bind.annotation.*;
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
class RfqStatusHistoryControllerTest {
  private final RfqStatusHistoryService service = mock(RfqStatusHistoryService.class);
  private final RfqResponseMapper responseMapper = mock(RfqResponseMapper.class);
  private final RfqStatusHistoryController controller = new RfqStatusHistoryController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void history_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<RfqStatusHistoryResponse> expected = mock(ContentResponse.class);
      when(service.history(id)).thenReturn(payload);
      when(responseMapper.toRfqStatusHistoryContent(payload)).thenReturn(expected);
      assertSame(expected, controller.history(id));
      verify(responseMapper).toRfqStatusHistoryContent(payload);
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
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/rfqs/not-a-uuid/status-history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
