package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.request.RfqItemRequest;
import com.fabbid.procurement.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqItemResponse;
import com.fabbid.procurement.rfq.service.RfqItemService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class RfqItemControllerTest {
  private final RfqItemService service = mock(RfqItemService.class);
  private final RfqResponseMapper responseMapper = mock(RfqResponseMapper.class);
  private final RfqItemController controller = new RfqItemController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void getItems_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<RfqItemDetailsResponse> expected = mock(ContentResponse.class);
      when(service.getItems(id)).thenReturn(payload);
      when(responseMapper.toRfqItemDetailsContent(payload)).thenReturn(expected);
      assertSame(expected, controller.getItems(id));
      verify(responseMapper).toRfqItemDetailsContent(payload);
      verify(service).getItems(id);
    }

    @Test void addItem_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      RfqItemRequest b = mock(RfqItemRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqItemResponse expected = mock(RfqItemResponse.class);
      when(service.addItem(id, b)).thenReturn(payload);
      when(responseMapper.toRfqItem(payload)).thenReturn(expected);
      assertSame(expected, controller.addItem(id, b));
      verify(responseMapper).toRfqItem(payload);
      verify(service).addItem(id, b);
    }

    @Test void editItem_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      RfqItemRequest b = mock(RfqItemRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqItemResponse expected = mock(RfqItemResponse.class);
      when(service.editItem(id, itemId, b)).thenReturn(payload);
      when(responseMapper.toRfqItem(payload)).thenReturn(expected);
      assertSame(expected, controller.editItem(id, itemId, b));
      verify(responseMapper).toRfqItem(payload);
      verify(service).editItem(id, itemId, b);
    }

    @Test void deleteItem_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      controller.deleteItem(id, itemId);
      verify(service).deleteItem(id, itemId);
    }
  }
  @Nested class NegativeTests {
    @Test void getItems_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.getItems(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.getItems(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void addItem_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      RfqItemRequest b = mock(RfqItemRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.addItem(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.addItem(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void editItem_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      RfqItemRequest b = mock(RfqItemRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.editItem(id, itemId, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.editItem(id, itemId, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void deleteItem_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      doThrow(failure).when(service).deleteItem(id, itemId);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.deleteItem(id, itemId)));
    }
  }
  @Nested class EdgeTests {
    @Test void getItems_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/rfqs/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void addItem_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/rfqs/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void editItem_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PUT, "/api/v1/rfqs/not-a-uuid/items/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void deleteItem_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.DELETE, "/api/v1/rfqs/not-a-uuid/items/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
