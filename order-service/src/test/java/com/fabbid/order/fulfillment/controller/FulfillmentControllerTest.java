package com.fabbid.order.fulfillment.controller;

import com.fabbid.order.fulfillment.dto.mapper.FulfillmentResponseMapper;
import com.fabbid.order.fulfillment.dto.request.OrderActionRequest;
import com.fabbid.order.fulfillment.service.FulfillmentService;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import jakarta.validation.Valid;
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
class FulfillmentControllerTest {
  private final FulfillmentService service = mock(FulfillmentService.class);
  private final FulfillmentResponseMapper responseMapper = mock(FulfillmentResponseMapper.class);
  private final FulfillmentController controller = new FulfillmentController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void action_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      OrderActionRequest b = mock(OrderActionRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      PurchaseOrderDetailsResponse expected = mock(PurchaseOrderDetailsResponse.class);
      when(service.action(id, action, b)).thenReturn(payload);
      when(responseMapper.toPurchaseOrderDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.action(id, action, b));
      verify(responseMapper).toPurchaseOrderDetails(payload);
      verify(service).action(id, action, b);
    }
  }
  @Nested class NegativeTests {
    @Test void action_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      OrderActionRequest b = mock(OrderActionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.action(id, action, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.action(id, action, b)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void action_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/orders/not-a-uuid/accept")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
