package com.fabbid.order.purchaseorder.controller;

import com.fabbid.order.purchaseorder.dto.mapper.PurchaseorderResponseMapper;
import com.fabbid.order.purchaseorder.dto.response.ContentResponse;
import com.fabbid.order.purchaseorder.dto.response.PageResponse;
import com.fabbid.order.purchaseorder.dto.response.PoItemResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderResponse;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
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
class PurchaseOrderControllerTest {
  private final PurchaseOrderService service = mock(PurchaseOrderService.class);
  private final PurchaseorderResponseMapper responseMapper = mock(PurchaseorderResponseMapper.class);
  private final PurchaseOrderController controller = new PurchaseOrderController(service, responseMapper);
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

    @Test void order_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      PurchaseOrderDetailsResponse expected = mock(PurchaseOrderDetailsResponse.class);
      when(service.order(id)).thenReturn(payload);
      when(responseMapper.toPurchaseOrderDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.order(id));
      verify(responseMapper).toPurchaseOrderDetails(payload);
      verify(service).order(id);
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

    @Test void order_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.order(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.order(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void items_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.items(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.items(id)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void order_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void items_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
