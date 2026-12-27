package com.fabbid.identity.notifications.dto.mapper;

import com.fabbid.identity.notifications.dto.request.NotificationRequest;
import java.util.*;

public final class NotificationsRequestMapper {
  private NotificationsRequestMapper() {}

  public static Map<String, Object> toFields(NotificationRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.companyId() != null) m.put("companyId", dto.companyId());
    if (dto.title() != null) m.put("title", dto.title());
    if (dto.message() != null) m.put("message", dto.message());
    if (dto.referenceModule() != null) m.put("referenceModule", dto.referenceModule());
    if (dto.referenceId() != null) m.put("referenceId", dto.referenceId());
    return m;
  }
}
