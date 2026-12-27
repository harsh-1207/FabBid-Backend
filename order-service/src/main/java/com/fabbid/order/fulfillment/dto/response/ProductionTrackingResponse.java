package com.fabbid.order.fulfillment.dto.response;

import com.fabbid.order.fulfillment.enums.ProductionStatus;
import java.time.*;
import java.util.*;

public record ProductionTrackingResponse(
    UUID id,
    UUID purchaseOrderId,
    ProductionStatus productionStatus,
    LocalDate expectedCompletionDate,
    LocalDate actualCompletionDate,
    String remarks,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
