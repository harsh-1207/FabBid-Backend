package com.fabbid.admin.order.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.order.dto.request.ModerateFeedbackRequest;
import com.fabbid.admin.order.dto.response.FeedbackResponse;
import com.fabbid.admin.order.dto.response.OrderStatusHistoryResponse;
import com.fabbid.admin.order.dto.response.PoItemResponse;
import com.fabbid.admin.order.dto.response.ProductionResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderResponse;
import com.fabbid.admin.order.dto.response.SupplierFeedbackResponse;
import com.fabbid.admin.order.enums.OrderStatus;
import com.fabbid.admin.order.service.OrderAdminService;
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
class OrderAdminControllerTest {
  private final OrderAdminService service = mock(OrderAdminService.class);
  private final OrderAdminController controller = new OrderAdminController(service);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      OrderStatus status = OrderStatus.values()[0];
      String q = "test";
      int page = 0;
      int size = 20;
      PageResponse<PurchaseOrderResponse> expected = mock(PageResponse.class);
      when(service.list(status, q, page, size)).thenReturn(expected);
      assertSame(expected, controller.list(status, q, page, size));
      verify(service).list(status, q, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      PurchaseOrderDetailsResponse expected = mock(PurchaseOrderDetailsResponse.class);
      when(service.detail(id)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(service).detail(id);
    }

    @Test void items_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<PoItemResponse> expected = mock(ContentResponse.class);
      when(service.items(id)).thenReturn(expected);
      assertSame(expected, controller.items(id));
      verify(service).items(id);
    }

    @Test void history_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<OrderStatusHistoryResponse> expected = mock(ContentResponse.class);
      when(service.history(id)).thenReturn(expected);
      assertSame(expected, controller.history(id));
      verify(service).history(id);
    }

    @Test void production_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ProductionResponse expected = mock(ProductionResponse.class);
      when(service.production(id)).thenReturn(expected);
      assertSame(expected, controller.production(id));
      verify(service).production(id);
    }

    @Test void feedback_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      FeedbackResponse expected = mock(FeedbackResponse.class);
      when(service.feedback(id)).thenReturn(expected);
      assertSame(expected, controller.feedback(id));
      verify(service).feedback(id);
    }

    @Test void moderate_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ModerateFeedbackRequest request = mock(ModerateFeedbackRequest.class);
      SupplierFeedbackResponse expected = mock(SupplierFeedbackResponse.class);
      when(service.moderate(id, request)).thenReturn(expected);
      assertSame(expected, controller.moderate(id, request));
      verify(service).moderate(id, request);
    }
  }
  @Nested class NegativeTests {
    @Test void list_propagatesBusinessRejection() throws Exception {
      OrderStatus status = OrderStatus.values()[0];
      String q = "test";
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.list(status, q, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.list(status, q, page, size)));
    }

    @Test void detail_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.detail(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.detail(id)));
    }

    @Test void items_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.items(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.items(id)));
    }

    @Test void history_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.history(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.history(id)));
    }

    @Test void production_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.production(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.production(id)));
    }

    @Test void feedback_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.feedback(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.feedback(id)));
    }

    @Test void moderate_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ModerateFeedbackRequest request = mock(ModerateFeedbackRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.moderate(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.moderate(id, request)));
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/orders").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/orders/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void items_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/orders/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void history_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/orders/not-a-uuid/history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void production_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/orders/not-a-uuid/production")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void feedback_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/orders/not-a-uuid/feedback")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void moderate_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/admin/orders/not-a-uuid/feedback/moderate")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
