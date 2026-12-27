package com.fabbid.procurement.rfq.dto.request;

import jakarta.validation.constraints.*;
import java.math.*;

public record RfqItemRequest(
    @NotBlank String itemName,
    String description,
    @NotNull @Positive BigDecimal quantity,
    BigDecimal targetUnitPrice,
    String technicalSpecification) {}
