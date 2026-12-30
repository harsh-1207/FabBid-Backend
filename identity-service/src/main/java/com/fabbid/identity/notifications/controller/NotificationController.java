package com.fabbid.identity.notifications.controller;

import com.fabbid.identity.common.dto.response.PageResponse;
import com.fabbid.identity.notifications.dto.mapper.NotificationsResponseMapper;
import com.fabbid.identity.notifications.dto.response.NotificationResponse;
import com.fabbid.identity.notifications.dto.response.UnreadCountResponse;
import com.fabbid.identity.notifications.service.NotificationService;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class NotificationController {
  private final NotificationService service;

  private final NotificationsResponseMapper responseMapper;

  public NotificationController(NotificationService service, NotificationsResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/notifications")
  public PageResponse<NotificationResponse> inbox(
      @RequestParam(defaultValue = "false") boolean unread,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return responseMapper.toNotificationPage(service.inbox(unread, page, size));
  }

  @GetMapping("/api/v1/notifications/unread-count")
  public UnreadCountResponse count() {
    return responseMapper.toUnreadCount(service.count());
  }

  @PatchMapping("/api/v1/notifications/{id}/read")
  public NotificationResponse read(@PathVariable UUID id) {
    return responseMapper.toNotification(service.read(id));
  }

  @DeleteMapping("/api/v1/notifications/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id) {
    service.delete(id);
  }

  @PatchMapping("/api/v1/notifications/read-all")
  public Map<String, Object> readAll() {
    return service.readAll();
  }
}
