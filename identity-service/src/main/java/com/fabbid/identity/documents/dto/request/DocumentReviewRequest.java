package com.fabbid.identity.documents.dto.request;

import com.fabbid.identity.documents.enums.DocumentStatus;
import jakarta.validation.constraints.*;

public record DocumentReviewRequest(
    @NotNull DocumentStatus status, String remarks, String reason, Long version) {}
