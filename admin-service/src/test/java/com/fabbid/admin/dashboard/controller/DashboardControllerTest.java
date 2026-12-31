package com.fabbid.admin.dashboard.controller;

import com.fabbid.admin.dashboard.dto.response.DashboardResponse;
import com.fabbid.admin.dashboard.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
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
class DashboardControllerTest {
  private final DashboardService service = mock(DashboardService.class);
  private final DashboardController controller = new DashboardController(service);
  @Nested class PositiveTests {
    @Test void dashboard_delegatesAndReturnsResponse() throws Exception {
      DashboardResponse expected = mock(DashboardResponse.class);
      when(service.dashboard()).thenReturn(expected);
      assertSame(expected, controller.dashboard());
      verify(service).dashboard();
    }
  }
  @Nested class NegativeTests {
    @Test void dashboard_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.dashboard()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.dashboard()));
    }
  }
}
