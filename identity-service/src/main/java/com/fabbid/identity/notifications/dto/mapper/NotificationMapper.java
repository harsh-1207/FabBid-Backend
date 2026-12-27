package com.fabbid.identity.notifications.dto.mapper;

import com.fabbid.identity.notifications.dto.response.NotificationResponse;
import com.fabbid.identity.notifications.entity.Notification;
import java.util.*;

public final class NotificationMapper {
  private NotificationMapper() {}

  public static NotificationResponse toResponse(Notification entity) {
    if (entity == null) return null;
    return new NotificationResponse(
        entity.id,
        entity.companyId,
        entity.title,
        entity.message,
        entity.referenceModule,
        entity.referenceId,
        entity.isRead,
        entity.readAt,
        entity.createdAt);
  }

  public static Map<String, Object> toMap(Notification entity) {
    NotificationResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("companyId", dto.companyId());
    m.put("title", dto.title());
    m.put("message", dto.message());
    m.put("referenceModule", dto.referenceModule());
    m.put("referenceId", dto.referenceId());
    m.put("isRead", dto.isRead());
    m.put("readAt", dto.readAt());
    m.put("createdAt", dto.createdAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<Notification> rows) {
    return rows.stream().map(NotificationMapper::toMap).toList();
  }
}
