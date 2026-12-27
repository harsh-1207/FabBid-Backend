package com.fabbid.auction.lifecycle.dto.request;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;

public record UpdateAuctionRequest(
    @NotNull OffsetDateTime startTime,
    @NotNull OffsetDateTime endTime,
    @NotNull @Positive BigDecimal minimumDecrement,
    String remarks,
    Long version) {}
