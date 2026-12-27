package com.fabbid.identity.notifications.dto.response;

import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import java.time.*;
import java.util.*;

public record NotificationResponse(
    UUID id,
    UUID companyId,
    String title,
    String message,
    NotificationReferenceModule referenceModule,
    UUID referenceId,
    Boolean isRead,
    OffsetDateTime readAt,
    OffsetDateTime createdAt) {}
