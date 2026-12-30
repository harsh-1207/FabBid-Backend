package com.fabbid.procurement.quotation.dto.request;

import com.fabbid.procurement.quotation.enums.QuotationStatus;
import jakarta.validation.constraints.*;

public record ChangeQuotationStatusRequest(
    @NotNull QuotationStatus status, @NotBlank @Size(max = 1000) String reason, Long version) {}
