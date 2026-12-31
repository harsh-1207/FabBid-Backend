package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import com.fabbid.order.fulfillment.dto.response.FeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.ProductionResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierFeedbackResponse;
import com.fabbid.order.purchaseorder.dto.mapper.PurchaseorderResponseMapper;
import com.fabbid.order.purchaseorder.dto.response.ContentResponse;
import com.fabbid.order.purchaseorder.dto.response.OrderStatusHistoryResponse;
import com.fabbid.order.purchaseorder.dto.response.PageResponse;
import com.fabbid.order.purchaseorder.dto.response.PoItemResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderResponse;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.service.AdminOrderService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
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
class AdminOrderControllerTest {
  private final AdminOrderService service = mock(AdminOrderService.class);
  private final PurchaseorderResponseMapper responseMapper = mock(PurchaseorderResponseMapper.class);
  private final AdminOrderController controller = new AdminOrderController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      OrderStatus status = OrderStatus.values()[0];
      String q = "test";
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<PurchaseOrderResponse> expected = mock(PageResponse.class);
      when(service.list(status, q, page, size)).thenReturn(payload);
      when(responseMapper.toPurchaseOrderPage(payload)).thenReturn(expected);
      assertSame(expected, controller.list(status, q, page, size));
      verify(responseMapper).toPurchaseOrderPage(payload);
      verify(service).list(status, q, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      PurchaseOrderDetailsResponse expected = mock(PurchaseOrderDetailsResponse.class);
      when(service.detail(id)).thenReturn(payload);
      when(responseMapper.toPurchaseOrderDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(responseMapper).toPurchaseOrderDetails(payload);
      verify(service).detail(id);
    }

    @Test void items_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<PoItemResponse> expected = mock(ContentResponse.class);
      when(service.items(id)).thenReturn(payload);
      when(responseMapper.toPoItemContent(payload)).thenReturn(expected);
      assertSame(expected, controller.items(id));
      verify(responseMapper).toPoItemContent(payload);
      verify(service).items(id);
    }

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

    @Test void feedback_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      FeedbackResponse expected = mock(FeedbackResponse.class);
      when(service.feedback(id)).thenReturn(payload);
      when(responseMapper.toFeedback(payload)).thenReturn(expected);
      assertSame(expected, controller.feedback(id));
      verify(responseMapper).toFeedback(payload);
      verify(service).feedback(id);
    }

    @Test void moderate_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ModerateFeedbackRequest request = mock(ModerateFeedbackRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      SupplierFeedbackResponse expected = mock(SupplierFeedbackResponse.class);
      when(service.moderate(id, request)).thenReturn(payload);
      when(responseMapper.toSupplierFeedback(payload)).thenReturn(expected);
      assertSame(expected, controller.moderate(id, request));
      verify(responseMapper).toSupplierFeedback(payload);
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
      verifyNoInteractions(responseMapper);
    }

    @Test void detail_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.detail(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.detail(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void items_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.items(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.items(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void history_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.history(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.history(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void production_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.production(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.production(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void feedback_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.feedback(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.feedback(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void moderate_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ModerateFeedbackRequest request = mock(ModerateFeedbackRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.moderate(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.moderate(id, request)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/order-administration/orders").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/order-administration/orders/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void items_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/order-administration/orders/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void history_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/order-administration/orders/not-a-uuid/history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void production_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/order-administration/orders/not-a-uuid/production")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void feedback_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/order-administration/orders/not-a-uuid/feedback")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void moderate_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/order-administration/orders/not-a-uuid/feedback/moderate")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
