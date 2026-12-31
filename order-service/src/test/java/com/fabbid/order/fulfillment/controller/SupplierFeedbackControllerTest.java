package com.fabbid.order.fulfillment.controller;

import com.fabbid.order.fulfillment.dto.mapper.FulfillmentResponseMapper;
import com.fabbid.order.fulfillment.dto.request.FeedbackRequest;
import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import com.fabbid.order.fulfillment.dto.response.FeedbackEligibilityResponse;
import com.fabbid.order.fulfillment.dto.response.FeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierFeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierRatingResponse;
import com.fabbid.order.fulfillment.service.SupplierFeedbackService;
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
class SupplierFeedbackControllerTest {
  private final SupplierFeedbackService service = mock(SupplierFeedbackService.class);
  private final FulfillmentResponseMapper responseMapper = mock(FulfillmentResponseMapper.class);
  private final SupplierFeedbackController controller = new SupplierFeedbackController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void feedbackEligibility_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      FeedbackEligibilityResponse expected = mock(FeedbackEligibilityResponse.class);
      when(service.feedbackEligibility(id)).thenReturn(payload);
      when(responseMapper.toFeedbackEligibility(payload)).thenReturn(expected);
      assertSame(expected, controller.feedbackEligibility(id));
      verify(responseMapper).toFeedbackEligibility(payload);
      verify(service).feedbackEligibility(id);
    }

    @Test void getFeedback_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      FeedbackResponse expected = mock(FeedbackResponse.class);
      when(service.getFeedback(id)).thenReturn(payload);
      when(responseMapper.toFeedback(payload)).thenReturn(expected);
      assertSame(expected, controller.getFeedback(id));
      verify(responseMapper).toFeedback(payload);
      verify(service).getFeedback(id);
    }

    @Test void rate_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      FeedbackRequest b = mock(FeedbackRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      SupplierFeedbackResponse expected = mock(SupplierFeedbackResponse.class);
      when(service.rate(id, b)).thenReturn(payload);
      when(responseMapper.toSupplierFeedback(payload)).thenReturn(expected);
      assertSame(expected, controller.rate(id, b));
      verify(responseMapper).toSupplierFeedback(payload);
      verify(service).rate(id, b);
    }

    @Test void supplierRating_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      SupplierRatingResponse expected = mock(SupplierRatingResponse.class);
      when(service.supplierRating(id)).thenReturn(payload);
      when(responseMapper.toSupplierRating(payload)).thenReturn(expected);
      assertSame(expected, controller.supplierRating(id));
      verify(responseMapper).toSupplierRating(payload);
      verify(service).supplierRating(id);
    }

    @Test void moderate_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ModerateFeedbackRequest b = mock(ModerateFeedbackRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      SupplierFeedbackResponse expected = mock(SupplierFeedbackResponse.class);
      when(service.moderate(id, b)).thenReturn(payload);
      when(responseMapper.toSupplierFeedback(payload)).thenReturn(expected);
      assertSame(expected, controller.moderate(id, b));
      verify(responseMapper).toSupplierFeedback(payload);
      verify(service).moderate(id, b);
    }
  }
  @Nested class NegativeTests {
    @Test void feedbackEligibility_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.feedbackEligibility(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.feedbackEligibility(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void getFeedback_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.getFeedback(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.getFeedback(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void rate_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      FeedbackRequest b = mock(FeedbackRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.rate(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.rate(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void supplierRating_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.supplierRating(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.supplierRating(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void moderate_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ModerateFeedbackRequest b = mock(ModerateFeedbackRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.moderate(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.moderate(id, b)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void feedbackEligibility_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/feedback/eligibility")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void getFeedback_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/feedback")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void supplierRating_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/supplier-rating")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void moderate_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/orders/not-a-uuid/feedback/moderate")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
