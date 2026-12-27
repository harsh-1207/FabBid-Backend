package com.fabbid.order.fulfillment.dto.request;

import com.fabbid.order.fulfillment.enums.FeedbackStatus;
import jakarta.validation.constraints.*;

public record ModerateFeedbackRequest(
    @NotNull FeedbackStatus status, String reason, String remarks) {}
