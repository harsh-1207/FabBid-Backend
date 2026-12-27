package com.fabbid.identity.notifications.dto.request;

import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import jakarta.validation.constraints.*;
import java.util.*;

public record NotificationRequest(
    @NotNull UUID companyId,
    @NotBlank String title,
    @NotBlank String message,
    @NotNull NotificationReferenceModule referenceModule,
    @NotNull UUID referenceId) {}
