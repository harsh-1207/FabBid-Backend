package com.fabbid.admin.quotation.dto.request;

import com.fabbid.admin.quotation.enums.QuotationStatus;
import jakarta.validation.constraints.*;

public record ChangeQuotationStatusRequest(
    @NotNull QuotationStatus status, @NotBlank @Size(max = 1000) String reason, Long version) {}
