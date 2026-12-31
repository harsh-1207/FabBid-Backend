package com.fabbid.procurement.quotation.controller;

import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.quotation.dto.mapper.QuotationResponseMapper;
import com.fabbid.procurement.quotation.dto.request.QuotationActionRequest;
import com.fabbid.procurement.quotation.dto.request.QuotationRequest;
import com.fabbid.procurement.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import com.fabbid.procurement.quotation.service.QuotationService;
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
class QuotationControllerTest {
  private final QuotationService service = mock(QuotationService.class);
  private final QuotationResponseMapper responseMapper = mock(QuotationResponseMapper.class);
  private final QuotationController controller = new QuotationController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void createQuote_delegatesAndReturnsResponse() throws Exception {
      UUID rfqId = UUID.randomUUID();
      QuotationRequest b = mock(QuotationRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.createQuote(rfqId, b)).thenReturn(payload);
      when(responseMapper.toQuotationDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.createQuote(rfqId, b));
      verify(responseMapper).toQuotationDetails(payload);
      verify(service).createQuote(rfqId, b);
    }

    @Test void quotes_delegatesAndReturnsResponse() throws Exception {
      UUID rfqId = UUID.randomUUID();
      QuotationStatus status = QuotationStatus.values()[0];
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<QuotationDetailsResponse> expected = mock(PageResponse.class);
      when(service.quotes(rfqId, status, page, size)).thenReturn(payload);
      when(responseMapper.toQuotationDetailsPage(payload)).thenReturn(expected);
      assertSame(expected, controller.quotes(rfqId, status, page, size));
      verify(responseMapper).toQuotationDetailsPage(payload);
      verify(service).quotes(rfqId, status, page, size);
    }

    @Test void rfqQuotes_delegatesAndReturnsResponse() throws Exception {
      UUID rfqId = UUID.randomUUID();
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<QuotationDetailsResponse> expected = mock(PageResponse.class);
      when(service.rfqQuotes(rfqId, page, size)).thenReturn(payload);
      when(responseMapper.toQuotationDetailsPage(payload)).thenReturn(expected);
      assertSame(expected, controller.rfqQuotes(rfqId, page, size));
      verify(responseMapper).toQuotationDetailsPage(payload);
      verify(service).rfqQuotes(rfqId, page, size);
    }

    @Test void quote_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.quote(id)).thenReturn(payload);
      when(responseMapper.toQuotationDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.quote(id));
      verify(responseMapper).toQuotationDetails(payload);
      verify(service).quote(id);
    }

    @Test void updateQuote_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      QuotationRequest b = mock(QuotationRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.updateQuote(id, b)).thenReturn(payload);
      when(responseMapper.toQuotationDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.updateQuote(id, b));
      verify(responseMapper).toQuotationDetails(payload);
      verify(service).updateQuote(id, b);
    }

    @Test void quoteAction_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      QuotationActionRequest b = mock(QuotationActionRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      QuotationDetailsResponse expected = mock(QuotationDetailsResponse.class);
      when(service.quoteAction(id, action, b)).thenReturn(payload);
      when(responseMapper.toQuotationDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.quoteAction(id, action, b));
      verify(responseMapper).toQuotationDetails(payload);
      verify(service).quoteAction(id, action, b);
    }

    @Test void associatedAuction_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.associatedAuction(id)).thenReturn(expected);
      assertSame(expected, controller.associatedAuction(id));
      verify(service).associatedAuction(id);
    }

    @Test void supplierProfile_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.supplierProfile(id)).thenReturn(expected);
      assertSame(expected, controller.supplierProfile(id));
      verify(service).supplierProfile(id);
    }

    @Test void rating_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.rating(id)).thenReturn(expected);
      assertSame(expected, controller.rating(id));
      verify(service).rating(id);
    }
  }
  @Nested class NegativeTests {
    @Test void createQuote_propagatesBusinessRejection() throws Exception {
      UUID rfqId = UUID.randomUUID();
      QuotationRequest b = mock(QuotationRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.createQuote(rfqId, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.createQuote(rfqId, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void quotes_propagatesBusinessRejection() throws Exception {
      UUID rfqId = UUID.randomUUID();
      QuotationStatus status = QuotationStatus.values()[0];
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.quotes(rfqId, status, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.quotes(rfqId, status, page, size)));
      verifyNoInteractions(responseMapper);
    }

    @Test void rfqQuotes_propagatesBusinessRejection() throws Exception {
      UUID rfqId = UUID.randomUUID();
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.rfqQuotes(rfqId, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.rfqQuotes(rfqId, page, size)));
      verifyNoInteractions(responseMapper);
    }

    @Test void quote_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.quote(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.quote(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void updateQuote_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      QuotationRequest b = mock(QuotationRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.updateQuote(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.updateQuote(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void quoteAction_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      QuotationActionRequest b = mock(QuotationActionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.quoteAction(id, action, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.quoteAction(id, action, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void associatedAuction_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.associatedAuction(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.associatedAuction(id)));
    }

    @Test void supplierProfile_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.supplierProfile(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.supplierProfile(id)));
    }

    @Test void rating_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.rating(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.rating(id)));
    }
  }
  @Nested class EdgeTests {
    @Test void createQuote_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/rfqs/not-a-uuid/quotations")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void quotes_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/quotations").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void rfqQuotes_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/rfqs/not-a-uuid/quotations")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void quote_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/quotations/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void updateQuote_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PUT, "/api/v1/quotations/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void quoteAction_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/quotations/not-a-uuid/submit")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void associatedAuction_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/quotations/not-a-uuid/auction")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void supplierProfile_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/quotations/not-a-uuid/supplier-profile")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void rating_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/quotations/not-a-uuid/supplier-rating")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
