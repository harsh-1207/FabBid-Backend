package com.fabbid.identity.companies.controller;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.common.dto.response.PageResponse;
import com.fabbid.identity.companies.dto.mapper.CompaniesResponseMapper;
import com.fabbid.identity.companies.dto.request.CompanyDecisionRequest;
import com.fabbid.identity.companies.dto.response.CompanyResponse;
import com.fabbid.identity.companies.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.service.AdminCompanyService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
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
class AdminCompanyControllerTest {
  private final AdminCompanyService service = mock(AdminCompanyService.class);
  private final CompaniesResponseMapper responseMapper = mock(CompaniesResponseMapper.class);
  private final AdminCompanyController controller = new AdminCompanyController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void list_delegatesAndReturnsResponse() throws Exception {
      String q = "test";
      CompanyRole companyRole = CompanyRole.values()[0];
      CompanyStatus status = CompanyStatus.values()[0];
      VerificationStatus verificationStatus = VerificationStatus.values()[0];
      Industry industry = Industry.values()[0];
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<CompanyResponse> expected = mock(PageResponse.class);
      when(service.list(q, companyRole, status, verificationStatus, industry, page, size)).thenReturn(payload);
      when(responseMapper.toCompanyPage(payload)).thenReturn(expected);
      assertSame(expected, controller.list(q, companyRole, status, verificationStatus, industry, page, size));
      verify(responseMapper).toCompanyPage(payload);
      verify(service).list(q, companyRole, status, verificationStatus, industry, page, size);
    }

    @Test void detail_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyResponse expected = mock(CompanyResponse.class);
      when(service.detail(id)).thenReturn(payload);
      when(responseMapper.toCompany(payload)).thenReturn(expected);
      assertSame(expected, controller.detail(id));
      verify(responseMapper).toCompany(payload);
      verify(service).detail(id);
    }

    @Test void adminHistory_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<CompanyVerificationHistoryResponse> expected = mock(ContentResponse.class);
      when(service.adminHistory(id)).thenReturn(payload);
      when(responseMapper.toCompanyVerificationHistoryContent(payload)).thenReturn(expected);
      assertSame(expected, controller.adminHistory(id));
      verify(responseMapper).toCompanyVerificationHistoryContent(payload);
      verify(service).adminHistory(id);
    }

    @Test void decision_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      CompanyDecisionRequest b = mock(CompanyDecisionRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyResponse expected = mock(CompanyResponse.class);
      when(service.decision(id, action, b)).thenReturn(payload);
      when(responseMapper.toCompany(payload)).thenReturn(expected);
      assertSame(expected, controller.decision(id, action, b));
      verify(responseMapper).toCompany(payload);
      verify(service).decision(id, action, b);
    }
  }
  @Nested class NegativeTests {
    @Test void list_propagatesBusinessRejection() throws Exception {
      String q = "test";
      CompanyRole companyRole = CompanyRole.values()[0];
      CompanyStatus status = CompanyStatus.values()[0];
      VerificationStatus verificationStatus = VerificationStatus.values()[0];
      Industry industry = Industry.values()[0];
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.list(q, companyRole, status, verificationStatus, industry, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.list(q, companyRole, status, verificationStatus, industry, page, size)));
      verifyNoInteractions(responseMapper);
    }

    @Test void detail_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.detail(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.detail(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void adminHistory_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.adminHistory(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.adminHistory(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void decision_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String action = "test";
      CompanyDecisionRequest b = mock(CompanyDecisionRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.decision(id, action, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.decision(id, action, b)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void list_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/identity-administration/companies").param("companyRole", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void detail_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/identity-administration/companies/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void adminHistory_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/identity-administration/companies/not-a-uuid/verification-history")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void decision_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/identity-administration/companies/not-a-uuid/approve")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
