package com.fabbid.identity.companies.controller;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.companies.dto.mapper.CompaniesResponseMapper;
import com.fabbid.identity.companies.dto.request.ChangePasswordRequest;
import com.fabbid.identity.companies.dto.request.UpdateCompanyRequest;
import com.fabbid.identity.companies.dto.request.VerificationSubmitRequest;
import com.fabbid.identity.companies.dto.response.CompanyResponse;
import com.fabbid.identity.companies.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.identity.companies.dto.response.VerificationResponse;
import com.fabbid.identity.companies.service.CompanyService;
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
class CompanyControllerTest {
  private final CompanyService service = mock(CompanyService.class);
  private final CompaniesResponseMapper responseMapper = mock(CompaniesResponseMapper.class);
  private final CompanyController controller = new CompanyController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void company_delegatesAndReturnsResponse() throws Exception {
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyResponse expected = mock(CompanyResponse.class);
      when(service.company()).thenReturn(payload);
      when(responseMapper.toCompany(payload)).thenReturn(expected);
      assertSame(expected, controller.company());
      verify(responseMapper).toCompany(payload);
      verify(service).company();
    }

    @Test void update_delegatesAndReturnsResponse() throws Exception {
      UpdateCompanyRequest b = mock(UpdateCompanyRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyResponse expected = mock(CompanyResponse.class);
      when(service.update(b)).thenReturn(payload);
      when(responseMapper.toCompany(payload)).thenReturn(expected);
      assertSame(expected, controller.update(b));
      verify(responseMapper).toCompany(payload);
      verify(service).update(b);
    }

    @Test void changePassword_delegatesAndReturnsResponse() throws Exception {
      ChangePasswordRequest b = mock(ChangePasswordRequest.class);
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.changePassword(b)).thenReturn(expected);
      assertSame(expected, controller.changePassword(b));
      verify(service).changePassword(b);
    }

    @Test void verification_delegatesAndReturnsResponse() throws Exception {
      Map<String, Object> payload = Map.of("result", "test-result");
      VerificationResponse expected = mock(VerificationResponse.class);
      when(service.verification()).thenReturn(payload);
      when(responseMapper.toVerification(payload)).thenReturn(expected);
      assertSame(expected, controller.verification());
      verify(responseMapper).toVerification(payload);
      verify(service).verification();
    }

    @Test void history_delegatesAndReturnsResponse() throws Exception {
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<CompanyVerificationHistoryResponse> expected = mock(ContentResponse.class);
      when(service.history()).thenReturn(payload);
      when(responseMapper.toCompanyVerificationHistoryContent(payload)).thenReturn(expected);
      assertSame(expected, controller.history());
      verify(responseMapper).toCompanyVerificationHistoryContent(payload);
      verify(service).history();
    }

    @Test void submit_delegatesAndReturnsResponse() throws Exception {
      VerificationSubmitRequest b = mock(VerificationSubmitRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyResponse expected = mock(CompanyResponse.class);
      when(service.submit(b)).thenReturn(payload);
      when(responseMapper.toCompany(payload)).thenReturn(expected);
      assertSame(expected, controller.submit(b));
      verify(responseMapper).toCompany(payload);
      verify(service).submit(b);
    }
  }
  @Nested class NegativeTests {
    @Test void company_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.company()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.company()));
      verifyNoInteractions(responseMapper);
    }

    @Test void update_propagatesBusinessRejection() throws Exception {
      UpdateCompanyRequest b = mock(UpdateCompanyRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.update(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.update(b)));
      verifyNoInteractions(responseMapper);
    }

    @Test void changePassword_propagatesBusinessRejection() throws Exception {
      ChangePasswordRequest b = mock(ChangePasswordRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.changePassword(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.changePassword(b)));
    }

    @Test void verification_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.verification()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.verification()));
      verifyNoInteractions(responseMapper);
    }

    @Test void history_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.history()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.history()));
      verifyNoInteractions(responseMapper);
    }

    @Test void submit_propagatesBusinessRejection() throws Exception {
      VerificationSubmitRequest b = mock(VerificationSubmitRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.submit(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.submit(b)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void update_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PATCH, "/api/v1/companies/me")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void changePassword_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/companies/me/change-password")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
