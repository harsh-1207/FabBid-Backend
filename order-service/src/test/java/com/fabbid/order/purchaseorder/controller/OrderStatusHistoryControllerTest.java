package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.purchaseorder.dto.mapper.PurchaseorderResponseMapper;
import com.fabbid.order.purchaseorder.dto.response.ContentResponse;
import com.fabbid.order.purchaseorder.dto.response.OrderStatusHistoryResponse;
import com.fabbid.order.purchaseorder.service.OrderStatusHistoryService;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.order.common.exception.ApiException;
import com.fabbid.order.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class OrderStatusHistoryControllerTest {
  private final OrderStatusHistoryService service = mock(OrderStatusHistoryService.class);
  private final PurchaseorderResponseMapper responseMapper = mock(PurchaseorderResponseMapper.class);
  private final OrderStatusHistoryController controller = new OrderStatusHistoryController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void history_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<OrderStatusHistoryResponse> expected = mock(ContentResponse.class);
      when(service.history(id)).thenReturn(payload);
      when(responseMapper.toOrderStatusHistoryContent(payload)).thenReturn(expected);
      assertSame(expected, controller.history(id));
      verify(responseMapper).toOrderStatusHistoryContent(payload);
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
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
