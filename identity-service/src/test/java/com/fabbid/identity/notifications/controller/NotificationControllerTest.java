package com.fabbid.identity.notifications.controller;

import com.fabbid.identity.common.dto.response.PageResponse;
import com.fabbid.identity.notifications.dto.mapper.NotificationsResponseMapper;
import com.fabbid.identity.notifications.dto.response.NotificationResponse;
import com.fabbid.identity.notifications.dto.response.UnreadCountResponse;
import com.fabbid.identity.notifications.service.NotificationService;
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
class NotificationControllerTest {
  private final NotificationService service = mock(NotificationService.class);
  private final NotificationsResponseMapper responseMapper = mock(NotificationsResponseMapper.class);
  private final NotificationController controller = new NotificationController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void inbox_delegatesAndReturnsResponse() throws Exception {
      boolean unread = true;
      int page = 0;
      int size = 20;
      Map<String, Object> payload = Map.of("result", "test-result");
      PageResponse<NotificationResponse> expected = mock(PageResponse.class);
      when(service.inbox(unread, page, size)).thenReturn(payload);
      when(responseMapper.toNotificationPage(payload)).thenReturn(expected);
      assertSame(expected, controller.inbox(unread, page, size));
      verify(responseMapper).toNotificationPage(payload);
      verify(service).inbox(unread, page, size);
    }

    @Test void count_delegatesAndReturnsResponse() throws Exception {
      Map<String, Object> payload = Map.of("result", "test-result");
      UnreadCountResponse expected = mock(UnreadCountResponse.class);
      when(service.count()).thenReturn(payload);
      when(responseMapper.toUnreadCount(payload)).thenReturn(expected);
      assertSame(expected, controller.count());
      verify(responseMapper).toUnreadCount(payload);
      verify(service).count();
    }

    @Test void read_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      NotificationResponse expected = mock(NotificationResponse.class);
      when(service.read(id)).thenReturn(payload);
      when(responseMapper.toNotification(payload)).thenReturn(expected);
      assertSame(expected, controller.read(id));
      verify(responseMapper).toNotification(payload);
      verify(service).read(id);
    }

    @Test void delete_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      controller.delete(id);
      verify(service).delete(id);
    }

    @Test void readAll_delegatesAndReturnsResponse() throws Exception {
      Map<String, Object> expected = Map.of("result", "test-result");
      when(service.readAll()).thenReturn(expected);
      assertSame(expected, controller.readAll());
      verify(service).readAll();
    }
  }
  @Nested class NegativeTests {
    @Test void inbox_propagatesBusinessRejection() throws Exception {
      boolean unread = true;
      int page = 0;
      int size = 20;
      ApiException failure = ApiException.forbidden();
      when(service.inbox(unread, page, size)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.inbox(unread, page, size)));
      verifyNoInteractions(responseMapper);
    }

    @Test void count_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.count()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.count()));
      verifyNoInteractions(responseMapper);
    }

    @Test void read_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.read(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.read(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void delete_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      doThrow(failure).when(service).delete(id);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.delete(id)));
    }

    @Test void readAll_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.readAll()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.readAll()));
    }
  }
  @Nested class EdgeTests {
    @Test void inbox_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/notifications").param("unread", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void read_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.PATCH, "/api/v1/notifications/not-a-uuid/read")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void delete_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.DELETE, "/api/v1/notifications/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
