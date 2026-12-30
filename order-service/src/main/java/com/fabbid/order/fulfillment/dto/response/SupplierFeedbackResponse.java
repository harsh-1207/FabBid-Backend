package com.fabbid.order.fulfillment.dto.response;

import com.fabbid.order.fulfillment.enums.FeedbackStatus;
import java.math.*;
import java.time.*;
import java.util.*;

public record SupplierFeedbackResponse(
    UUID id,
    UUID purchaseOrderId,
    UUID buyerCompanyId,
    UUID supplierCompanyId,
    BigDecimal overallRating,
    Integer productQualityRating,
    Integer deliveryTimelinessRating,
    Integer communicationRating,
    Integer serviceEfficiencyRating,
    String comments,
    FeedbackStatus status,
    OffsetDateTime submittedAt,
    OffsetDateTime updatedAt) {}
