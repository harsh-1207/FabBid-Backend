package com.fabbid.procurement.quotation.dto.request;

import jakarta.validation.constraints.*;
import java.math.*;
import java.util.*;

public record QuotationItemRequest(
    @NotNull UUID rfqItemId,
    @NotNull @PositiveOrZero BigDecimal unitPrice,
    @PositiveOrZero Integer leadTimeDays,
    String remarks) {}
