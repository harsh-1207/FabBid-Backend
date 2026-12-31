package com.fabbid.admin.company.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.company.dto.request.CompanyDecisionRequest;
import com.fabbid.admin.company.dto.response.CompanyResponse;
import com.fabbid.admin.company.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.admin.company.enums.CompanyRole;
import com.fabbid.admin.company.enums.CompanyStatus;
import com.fabbid.admin.company.enums.VerificationStatus;
import com.fabbid.admin.company.service.CompanyAdminService;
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
class CompanyAdminControllerTest {
  private final CompanyAdminService service = mock(CompanyAdminService.class);
  private final CompanyAdminController controller = new CompanyAdminController(service);
  @Nested class PositiveTests {
    @Test void companies_delegatesAndReturnsResponse() throws Exception {
      String q = "test";
      CompanyRole companyRole = CompanyRole.values()[0];
      CompanyStatus status = CompanyStatus.values()[0];
      VerificationStatus verificationStatus = VerificationStatus.values()[0];
      Industry industry = Industry.values()[0];
      int page = 0;
      int size = 20;
      PageResponse<CompanyResponse> expected = mock(PageResponse.class);
      when(service.companies(q, companyRole, status, verificationStatus, industry, page, size)).thenReturn(expected);
      assertSame(expected, controller.companies(q, companyRole, status, verificationStatus, industry, page, size));
      verify(service).companies(q, companyRole, status, verificationStatus, industry, page, size);
    }

    @Test void company_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      CompanyResponse expected = mock(CompanyResponse.class);
      when(service.company(id)).thenReturn(expected);
      assertSame(expected, controller.company(id));
      verify(service).company(id);
    }

    @Test void verificationHistory_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<CompanyVerificationHistoryResponse> expected = mock(ContentResponse.class);
      when(service.verificationHistory(id)).thenReturn(expected);
      assertSame(expected, controller.verificationHistory(id));
      verify(service).verificationHistory(id);
    }

    @Test void decision_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      CompanyDecisionRequest request = mock(CompanyDecisionRequest.class);
      CompanyResponse expected = mock(CompanyResponse.class);
      when(service.decision(id, action, request)).thenReturn(expected);
      assertSame(expected, controller.decision(id, action, request));
      verify(service).decision(id, action, request);
    }
  }
  @Nested class NegativeTests {
    @Test void companies_propagatesBusinessRejection() throws Exception {
      String q = "test";
      CompanyRole companyRole = CompanyRole.values()[0];
      CompanyStatus status = CompanyStatus.values()[0];
      VerificationStatus verificationStatus = VerificationStatus.values()[0];
      Industry industry = Industry.values()[0];
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.companies(q, companyRole, status, verificationStatus, industry, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.companies(q, companyRole, status, verificationStatus, industry, page, size)));
    }

    @Test void company_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.company(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.company(id)));
    }

    @Test void verificationHistory_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.verificationHistory(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.verificationHistory(id)));
    }

    @Test void decision_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      CompanyDecisionRequest request = mock(CompanyDecisionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.decision(id, action, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.decision(id, action, request)));
    }
  }
  @Nested class EdgeTests {
    @Test void companies_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/companies").param("companyRole", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void company_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/companies/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void verificationHistory_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/companies/not-a-uuid/verification-history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void decision_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/admin/companies/not-a-uuid/test")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
