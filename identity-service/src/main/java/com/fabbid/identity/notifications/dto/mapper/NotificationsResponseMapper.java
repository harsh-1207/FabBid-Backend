package com.fabbid.identity.notifications.dto.mapper;

import com.fabbid.identity.common.dto.response.PageResponse;
import com.fabbid.identity.notifications.dto.response.NotificationResponse;
import com.fabbid.identity.notifications.dto.response.UnreadCountResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class NotificationsResponseMapper {
  private final ObjectMapper mapper;

  public NotificationsResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public PageResponse<NotificationResponse> toNotificationPage(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(PageResponse.class, NotificationResponse.class));
  }

  public NotificationResponse toNotification(Map<String, Object> payload) {
    return mapper.convertValue(payload, NotificationResponse.class);
  }

  public UnreadCountResponse toUnreadCount(Map<String, Object> payload) {
    return mapper.convertValue(payload, UnreadCountResponse.class);
  }
}
