package com.fabbid.procurement.rfq.dto.response;

import java.math.*;
import java.time.*;
import java.util.*;

public record RfqItemResponse(
    UUID id,
    UUID rfqId,
    String itemName,
    String description,
    BigDecimal quantity,
    BigDecimal targetUnitPrice,
    String technicalSpecification,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
