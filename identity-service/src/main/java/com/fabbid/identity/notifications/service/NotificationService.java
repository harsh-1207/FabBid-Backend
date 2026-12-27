package com.fabbid.identity.notifications.service;

import com.fabbid.identity.notifications.dto.request.NotificationRequest;
import java.util.*;

public interface NotificationService {
  Map<String, Object> inbox(boolean unread, int page, int size);

  Map<String, Object> count();

  Map<String, Object> read(UUID id);

  void delete(UUID id);

  Map<String, Object> readAll();

  Map<String, Object> internalNotice(NotificationRequest request);
}
