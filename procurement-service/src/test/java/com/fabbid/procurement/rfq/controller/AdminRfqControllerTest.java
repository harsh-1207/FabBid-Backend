package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqResponse;
import com.fabbid.procurement.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import com.fabbid.procurement.rfq.service.AdminRfqService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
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
class AdminRfqControllerTest {
  private final AdminRfqService service = mock(AdminRfqService.class);
  private final RfqResponseMapper responseMapper = mock(RfqResponseMapper.class);
  private final AdminRfqController controller = new AdminRfqController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      RfqStatus status = RfqStatus.values()[0];
      Industry industry = Industry.values()[0];
      String q = "test";
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<RfqResponse> expected = mock(PageResponse.class);
      when(service.list(status, industry, q, page, size)).thenReturn(payload);
      when(responseMapper.toRfqPage(payload)).thenReturn(expected);
      assertSame(expected, controller.list(status, industry, q, page, size));
      verify(responseMapper).toRfqPage(payload);
      verify(service).list(status, industry, q, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.detail(id)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).detail(id);
    }

    @Test void items_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<RfqItemDetailsResponse> expected = mock(ContentResponse.class);
      when(service.items(id)).thenReturn(payload);
      when(responseMapper.toRfqItemDetailsContent(payload)).thenReturn(expected);
      assertSame(expected, controller.items(id));
      verify(responseMapper).toRfqItemDetailsContent(payload);
      verify(service).items(id);
    }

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

    @Test void update_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      RfqRequest request = mock(RfqRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.update(id, request)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.update(id, request));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).update(id, request);
    }

    @Test void changeStatus_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeRfqStatusRequest request = mock(ChangeRfqStatusRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.changeStatus(id, request)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.changeStatus(id, request));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).changeStatus(id, request);
    }
  }
  @Nested class NegativeTests {
    @Test void list_propagatesBusinessRejection() throws Exception {
      RfqStatus status = RfqStatus.values()[0];
      Industry industry = Industry.values()[0];
      String q = "test";
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.list(status, industry, q, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.list(status, industry, q, page, size)));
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

    @Test void update_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      RfqRequest request = mock(RfqRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.update(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.update(id, request)));
      verifyNoInteractions(responseMapper);
    }

    @Test void changeStatus_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeRfqStatusRequest request = mock(ChangeRfqStatusRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.changeStatus(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.changeStatus(id, request)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/procurement-administration/rfqs").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/procurement-administration/rfqs/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void items_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/procurement-administration/rfqs/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void history_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/procurement-administration/rfqs/not-a-uuid/status-history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void update_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PUT, "/api/v1/procurement-administration/rfqs/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void changeStatus_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PATCH, "/api/v1/procurement-administration/rfqs/not-a-uuid/status")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
