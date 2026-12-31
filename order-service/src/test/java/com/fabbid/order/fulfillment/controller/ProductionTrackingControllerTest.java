package com.fabbid.order.fulfillment.controller;

import com.fabbid.order.fulfillment.dto.mapper.FulfillmentResponseMapper;
import com.fabbid.order.fulfillment.dto.response.ProductionResponse;
import com.fabbid.order.fulfillment.service.ProductionTrackingService;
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
class ProductionTrackingControllerTest {
  private final ProductionTrackingService service = mock(ProductionTrackingService.class);
  private final FulfillmentResponseMapper responseMapper = mock(FulfillmentResponseMapper.class);
  private final ProductionTrackingController controller = new ProductionTrackingController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void production_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ProductionResponse expected = mock(ProductionResponse.class);
      when(service.production(id)).thenReturn(payload);
      when(responseMapper.toProduction(payload)).thenReturn(expected);
      assertSame(expected, controller.production(id));
      verify(responseMapper).toProduction(payload);
      verify(service).production(id);
    }
  }
  @Nested class NegativeTests {
    @Test void production_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.production(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.production(id)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void production_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/production")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
