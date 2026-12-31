package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.fulfillment.service.SupplierFeedbackService;
import com.fabbid.order.purchaseorder.dto.request.CreateOrderRequest;
import com.fabbid.order.purchaseorder.service.OrderInternalService;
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
class OrderInternalControllerTest {
  private final OrderInternalService service = mock(OrderInternalService.class);
  private final SupplierFeedbackService secondaryService = mock(SupplierFeedbackService.class);
  private final OrderInternalController controller = new OrderInternalController(service, secondaryService);
  @Nested class PositiveTests {
    @Test void create_delegatesAndReturnsResponse() throws Exception {
      CreateOrderRequest b = mock(CreateOrderRequest.class);
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.create(b)).thenReturn(expected);
      assertSame(expected, controller.create(b));
      verify(service).create(b);
    }

    @Test void lookup_delegatesAndReturnsResponse() throws Exception {
      String key = "test";
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.lookup(key, id)).thenReturn(expected);
      assertSame(expected, controller.lookup(key, id));
      verify(service).lookup(key, id);
    }

    @Test void internalRating_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(secondaryService.internalRating(id)).thenReturn(expected);
      assertSame(expected, controller.internalRating(id));
      verify(secondaryService).internalRating(id);
    }
  }
  @Nested class NegativeTests {
    @Test void create_propagatesBusinessRejection() throws Exception {
      CreateOrderRequest b = mock(CreateOrderRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.create(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.create(b)));
    }

    @Test void lookup_propagatesBusinessRejection() throws Exception {
      String key = "test";
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.lookup(key, id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.lookup(key, id)));
    }

    @Test void internalRating_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(secondaryService.internalRating(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.internalRating(id)));
    }
  }
  @Nested class EdgeTests {
    @Test void create_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/internal/v1/orders/from-auction")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, secondaryService);
    }

    @Test void lookup_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/orders/by-rfq/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, secondaryService);
    }

    @Test void internalRating_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/orders/rating/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, secondaryService);
    }
  }
}
