package com.fabbid.admin.quotation.controller;

import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.admin.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.admin.quotation.enums.QuotationStatus;
import com.fabbid.admin.quotation.service.QuotationAdminService;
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
class QuotationAdminControllerTest {
  private final QuotationAdminService service = mock(QuotationAdminService.class);
  private final QuotationAdminController controller = new QuotationAdminController(service);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      UUID rfqId = UUID.randomUUID();
      QuotationStatus status = QuotationStatus.values()[0];
      int page = 0;
      int size = 20;
      PageResponse<QuotationDetailsResponse> expected = mock(PageResponse.class);
      when(service.list(rfqId, status, page, size)).thenReturn(expected);
      assertSame(expected, controller.list(rfqId, status, page, size));
      verify(service).list(rfqId, status, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.detail(id)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(service).detail(id);
    }

    @Test void changeStatus_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeQuotationStatusRequest request = mock(ChangeQuotationStatusRequest.class);
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.changeStatus(id, request)).thenReturn(expected);
      assertSame(expected, controller.changeStatus(id, request));
      verify(service).changeStatus(id, request);
    }
  }
  @Nested class NegativeTests {
    @Test void list_propagatesBusinessRejection() throws Exception {
      UUID rfqId = UUID.randomUUID();
      QuotationStatus status = QuotationStatus.values()[0];
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.list(rfqId, status, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.list(rfqId, status, page, size)));
    }

    @Test void detail_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.detail(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.detail(id)));
    }

    @Test void changeStatus_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeQuotationStatusRequest request = mock(ChangeQuotationStatusRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.changeStatus(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.changeStatus(id, request)));
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/quotations").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/quotations/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void changeStatus_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PATCH, "/api/v1/admin/quotations/not-a-uuid/status")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
