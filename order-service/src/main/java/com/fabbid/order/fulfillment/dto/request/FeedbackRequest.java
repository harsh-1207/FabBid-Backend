package com.fabbid.order.fulfillment.dto.request;

import jakarta.validation.constraints.*;

public record FeedbackRequest(
    @NotNull @Min(1) @Max(5) Integer productQualityRating,
    @NotNull @Min(1) @Max(5) Integer deliveryTimelinessRating,
    @NotNull @Min(1) @Max(5) Integer communicationRating,
    @NotNull @Min(1) @Max(5) Integer serviceEfficiencyRating,
    String comments) {}
