package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.request.CancelRfqRequest;
import com.fabbid.procurement.rfq.dto.request.PublishRfqRequest;
import com.fabbid.procurement.rfq.dto.request.RfqDeadlineRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqResponse;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import com.fabbid.procurement.rfq.service.RfqService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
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
class RfqControllerTest {
  private final RfqService service = mock(RfqService.class);
  private final RfqResponseMapper responseMapper = mock(RfqResponseMapper.class);
  private final RfqController controller = new RfqController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void create_delegatesAndReturnsResponse() throws Exception {
      RfqRequest b = mock(RfqRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.create(b)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.create(b));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).create(b);
    }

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

    @Test void get_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.get(id)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.get(id));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).get(id);
    }

    @Test void update_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      RfqRequest b = mock(RfqRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.update(id, b)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.update(id, b));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).update(id, b);
    }

    @Test void updateDeadline_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      RfqDeadlineRequest b = mock(RfqDeadlineRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.updateDeadline(id, b)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.updateDeadline(id, b));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).updateDeadline(id, b);
    }

    @Test void publish_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      PublishRfqRequest b = mock(PublishRfqRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDetailsResponse expected = mock(RfqDetailsResponse.class);
      when(service.publish(id, b)).thenReturn(payload);
      when(responseMapper.toRfqDetails(payload)).thenReturn(expected);
      assertSame(expected, controller.publish(id, b));
      verify(responseMapper).toRfqDetails(payload);
      verify(service).publish(id, b);
    }

    @Test void cancel_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      CancelRfqRequest b = mock(CancelRfqRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqResponse expected = mock(RfqResponse.class);
      when(service.cancel(id, b)).thenReturn(payload);
      when(responseMapper.toRfq(payload)).thenReturn(expected);
      assertSame(expected, controller.cancel(id, b));
      verify(responseMapper).toRfq(payload);
      verify(service).cancel(id, b);
    }
  }
  @Nested class NegativeTests {
    @Test void create_propagatesBusinessRejection() throws Exception {
      RfqRequest b = mock(RfqRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.create(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.create(b)));
      verifyNoInteractions(responseMapper);
    }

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

    @Test void get_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.get(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.get(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void update_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      RfqRequest b = mock(RfqRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.update(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.update(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void updateDeadline_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      RfqDeadlineRequest b = mock(RfqDeadlineRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.updateDeadline(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.updateDeadline(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void publish_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      PublishRfqRequest b = mock(PublishRfqRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.publish(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.publish(id, b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void cancel_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      CancelRfqRequest b = mock(CancelRfqRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.cancel(id, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.cancel(id, b)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void create_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/rfqs")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/rfqs").param("status", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void get_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/rfqs/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void update_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PUT, "/api/v1/rfqs/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void updateDeadline_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PATCH, "/api/v1/rfqs/not-a-uuid/deadline")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void publish_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/rfqs/not-a-uuid/publish")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void cancel_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/rfqs/not-a-uuid/cancel")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
