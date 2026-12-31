package com.fabbid.identity.companies.controller;

import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.service.IdentityInternalService;
import com.fabbid.identity.notifications.dto.request.NotificationRequest;
import com.fabbid.identity.notifications.service.NotificationService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class IdentityInternalControllerTest {
  private final IdentityInternalService service = mock(IdentityInternalService.class);
  private final NotificationService secondaryService = mock(NotificationService.class);
  private final IdentityInternalController controller = new IdentityInternalController(service, secondaryService);
  @Nested class PositiveTests {
    @Test void eligibility_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.eligibility(id)).thenReturn(expected);
      assertSame(expected, controller.eligibility(id));
      verify(service).eligibility(id);
    }

    @Test void supplierProfile_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.supplierProfile(id)).thenReturn(expected);
      assertSame(expected, controller.supplierProfile(id));
      verify(service).supplierProfile(id);
    }

    @Test void matching_delegatesAndReturnsResponse() throws Exception {
      Industry industry = Industry.values()[0];
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.matching(industry)).thenReturn(expected);
      assertSame(expected, controller.matching(industry));
      verify(service).matching(industry);
    }

    @Test void internalNotice_delegatesAndReturnsResponse() throws Exception {
      NotificationRequest b = mock(NotificationRequest.class);
      Map<String, Object> expected = Map.of("result", "test-result");
      when(secondaryService.internalNotice(b)).thenReturn(expected);
      assertSame(expected, controller.internalNotice(b));
      verify(secondaryService).internalNotice(b);
    }
  }
  @Nested class NegativeTests {
    @Test void eligibility_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.eligibility(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.eligibility(id)));
    }

    @Test void supplierProfile_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.supplierProfile(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.supplierProfile(id)));
    }

    @Test void matching_propagatesBusinessRejection() throws Exception {
      Industry industry = Industry.values()[0];
      ApiException failure = ApiException.forbidden();
      when(service.matching(industry)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.matching(industry)));
    }

    @Test void internalNotice_propagatesBusinessRejection() throws Exception {
      NotificationRequest b = mock(NotificationRequest.class);
      ApiException failure = ApiException.forbidden();
      when(secondaryService.internalNotice(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.internalNotice(b)));
    }
  }
  @Nested class EdgeTests {
    @Test void eligibility_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/identity/companies/not-a-uuid/eligibility")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, secondaryService);
    }

    @Test void supplierProfile_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/identity/companies/not-a-uuid/supplier-profile")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, secondaryService);
    }

    @Test void matching_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/internal/v1/identity/matching-suppliers").param("industry", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, secondaryService);
    }

    @Test void internalNotice_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/internal/v1/identity/notifications")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, secondaryService);
    }
  }
}
