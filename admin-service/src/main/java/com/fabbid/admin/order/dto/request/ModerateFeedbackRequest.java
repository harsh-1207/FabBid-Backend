package com.fabbid.admin.order.dto.request;

import com.fabbid.admin.order.enums.FeedbackStatus;
import jakarta.validation.constraints.*;

public record ModerateFeedbackRequest(
    @NotNull FeedbackStatus status, String reason, String remarks) {}
