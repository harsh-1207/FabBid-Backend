package com.fabbid.admin.rfq.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.admin.rfq.dto.request.RfqRequest;
import com.fabbid.admin.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqResponse;
import com.fabbid.admin.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.admin.rfq.enums.RfqStatus;
import com.fabbid.admin.rfq.service.RfqAdminService;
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
class RfqAdminControllerTest {
  private final RfqAdminService service = mock(RfqAdminService.class);
  private final RfqAdminController controller = new RfqAdminController(service);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      RfqStatus status = RfqStatus.values()[0];
      Industry industry = Industry.values()[0];
      String q = "test";
      int page = 0;
      int size = 20;
      PageResponse<RfqResponse> expected = mock(PageResponse.class);
      when(service.list(status, industry, q, page, size)).thenReturn(expected);
      assertSame(expected, controller.list(status, industry, q, page, size));
      verify(service).list(status, industry, q, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.detail(id)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(service).detail(id);
    }

    @Test void items_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<RfqItemDetailsResponse> expected = mock(ContentResponse.class);
      when(service.items(id)).thenReturn(expected);
      assertSame(expected, controller.items(id));
      verify(service).items(id);
    }

    @Test void history_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<RfqStatusHistoryResponse> expected = mock(ContentResponse.class);
      when(service.history(id)).thenReturn(expected);
      assertSame(expected, controller.history(id));
      verify(service).history(id);
    }

    @Test void update_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      RfqRequest request = mock(RfqRequest.class);
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.update(id, request)).thenReturn(expected);
      assertSame(expected, controller.update(id, request));
      verify(service).update(id, request);
    }

    @Test void changeStatus_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeRfqStatusRequest request = mock(ChangeRfqStatusRequest.class);
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.changeStatus(id, request)).thenReturn(expected);
      assertSame(expected, controller.changeStatus(id, request));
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

    @Test void update_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      RfqRequest request = mock(RfqRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.update(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.update(id, request)));
    }

    @Test void changeStatus_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeRfqStatusRequest request = mock(ChangeRfqStatusRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.changeStatus(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.changeStatus(id, request)));
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/rfqs").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/rfqs/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void items_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/rfqs/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void history_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/rfqs/not-a-uuid/status-history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void update_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PUT, "/api/v1/admin/rfqs/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void changeStatus_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PATCH, "/api/v1/admin/rfqs/not-a-uuid/status")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
