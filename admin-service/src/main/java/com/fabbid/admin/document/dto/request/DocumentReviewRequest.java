package com.fabbid.admin.document.dto.request;

import com.fabbid.admin.document.enums.DocumentStatus;
import jakarta.validation.constraints.*;

public record DocumentReviewRequest(
    @NotNull DocumentStatus status, String remarks, String reason, Long version) {}
