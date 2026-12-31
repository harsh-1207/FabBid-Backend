package com.fabbid.procurement.quotation.controller;

import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.quotation.dto.mapper.QuotationResponseMapper;
import com.fabbid.procurement.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.procurement.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import com.fabbid.procurement.quotation.service.AdminQuotationService;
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
class AdminQuotationControllerTest {
  private final AdminQuotationService service = mock(AdminQuotationService.class);
  private final QuotationResponseMapper responseMapper = mock(QuotationResponseMapper.class);
  private final AdminQuotationController controller = new AdminQuotationController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      UUID rfqId = UUID.randomUUID();
      QuotationStatus status = QuotationStatus.values()[0];
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<QuotationDetailsResponse> expected = mock(PageResponse.class);
      when(service.list(rfqId, status, page, size)).thenReturn(payload);
      when(responseMapper.toQuotationDetailsPage(payload)).thenReturn(expected);
      assertSame(expected, controller.list(rfqId, status, page, size));
      verify(responseMapper).toQuotationDetailsPage(payload);
      verify(service).list(rfqId, status, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.detail(id)).thenReturn(payload);
      when(responseMapper.toQuotationDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(responseMapper).toQuotationDetails(payload);
      verify(service).detail(id);
    }

    @Test void changeStatus_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeQuotationStatusRequest request = mock(ChangeQuotationStatusRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.changeStatus(id, request)).thenReturn(payload);
      when(responseMapper.toQuotationDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.changeStatus(id, request));
      verify(responseMapper).toQuotationDetails(payload);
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
      verifyNoInteractions(responseMapper);
    }

    @Test void detail_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.detail(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.detail(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void changeStatus_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ChangeQuotationStatusRequest request = mock(ChangeQuotationStatusRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.changeStatus(id, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.changeStatus(id, request)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/procurement-administration/quotations").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/procurement-administration/quotations/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void changeStatus_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PATCH, "/api/v1/procurement-administration/quotations/not-a-uuid/status")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
