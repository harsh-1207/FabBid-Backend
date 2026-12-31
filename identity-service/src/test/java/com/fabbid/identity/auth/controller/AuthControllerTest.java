package com.fabbid.identity.auth.controller;

import com.fabbid.identity.auth.dto.request.LoginRequest;
import com.fabbid.identity.auth.dto.request.RegisterRequest;
import com.fabbid.identity.auth.dto.response.LoginResponse;
import com.fabbid.identity.auth.dto.response.RegistrationResponse;
import com.fabbid.identity.auth.service.AuthService;
import com.fabbid.identity.companies.dto.response.CompanySummaryResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class AuthControllerTest {
  private final AuthService service = mock(AuthService.class);
  private final AuthController controller = new AuthController(service);
  @Nested class PositiveTests {
    @Test void register_delegatesAndReturnsResponse() throws Exception {
      RegisterRequest b = mock(RegisterRequest.class);
      RegistrationResponse expected = mock(RegistrationResponse.class);
      when(service.register(b)).thenReturn(expected);
      assertSame(expected, controller.register(b));
      verify(service).register(b);
    }

    @Test void login_delegatesAndReturnsResponse() throws Exception {
      LoginRequest b = mock(LoginRequest.class);
      LoginResponse expected = mock(LoginResponse.class);
      when(service.login(b)).thenReturn(expected);
      assertSame(expected, controller.login(b));
      verify(service).login(b);
    }

    @Test void refresh_delegatesAndReturnsResponse() throws Exception {
      AuthController.RefreshRequest request = new AuthController.RefreshRequest("test-refresh-token");
      LoginResponse expected = mock(LoginResponse.class);
      when(service.refresh(request.refreshToken())).thenReturn(expected);
      assertSame(expected, controller.refresh(request));
      verify(service).refresh(request.refreshToken());
    }

    @Test void revoke_delegatesAndReturnsResponse() throws Exception {
      AuthController.RefreshRequest request = new AuthController.RefreshRequest("test-refresh-token");
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.revoke(request.refreshToken())).thenReturn(expected);
      assertSame(expected, controller.revoke(request));
      verify(service).revoke(request.refreshToken());
    }

    @Test void me_delegatesAndReturnsResponse() throws Exception {
      CompanySummaryResponse expected = mock(CompanySummaryResponse.class);
      when(service.me()).thenReturn(expected);
      assertSame(expected, controller.me());
      verify(service).me();
    }

    @Test void logout_delegatesAndReturnsResponse() throws Exception {
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.logout()).thenReturn(expected);
      assertSame(expected, controller.logout());
      verify(service).logout();
    }
  }
  @Nested class NegativeTests {
    @Test void register_propagatesBusinessRejection() throws Exception {
      RegisterRequest b = mock(RegisterRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.register(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.register(b)));
    }

    @Test void login_propagatesBusinessRejection() throws Exception {
      LoginRequest b = mock(LoginRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.login(b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.login(b)));
    }

    @Test void refresh_propagatesBusinessRejection() throws Exception {
      AuthController.RefreshRequest request = new AuthController.RefreshRequest("test-refresh-token");
      ApiException failure = ApiException.forbidden();
      when(service.refresh(request.refreshToken())).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.refresh(request)));
    }

    @Test void revoke_propagatesBusinessRejection() throws Exception {
      AuthController.RefreshRequest request = new AuthController.RefreshRequest("test-refresh-token");
      ApiException failure = ApiException.forbidden();
      when(service.revoke(request.refreshToken())).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.revoke(request)));
    }

    @Test void me_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.me()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.me()));
    }

    @Test void logout_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.logout()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.logout()));
    }
  }
  @Nested class EdgeTests {
    @Test void register_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auth/register")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void login_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auth/login")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void refresh_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auth/refresh")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void revoke_rejectsMissingBody() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/auth/revoke")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
