package com.fabbid.admin.rfq.dto.request;

import com.fabbid.admin.common.enums.Industry;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;

public record RfqRequest(
    @NotBlank String title,
    @NotBlank String description,
    @NotNull Industry industry,
    @NotBlank String currencyCode,
    @NotNull OffsetDateTime quotationSubmittionDeadline,
    LocalDate expectedDeliveryDate,
    BigDecimal budgetAmount,
    String deliveryLocation,
    String termsAndConditions,
    @Valid List<RfqItemRequest> items,
    Long version) {}
