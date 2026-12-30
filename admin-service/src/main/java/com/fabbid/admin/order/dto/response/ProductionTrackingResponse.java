package com.fabbid.admin.order.dto.response;

import java.time.*;
import java.util.*;

public record ProductionTrackingResponse(
    UUID id,
    UUID purchaseOrderId,
    String productionStatus,
    LocalDate expectedCompletionDate,
    LocalDate actualCompletionDate,
    String remarks,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
