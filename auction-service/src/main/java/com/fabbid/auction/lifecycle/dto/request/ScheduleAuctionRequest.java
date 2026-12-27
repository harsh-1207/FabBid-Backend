package com.fabbid.auction.lifecycle.dto.request;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;

public record ScheduleAuctionRequest(
    @NotNull UUID rfqId,
    @NotNull OffsetDateTime startTime,
    @NotNull OffsetDateTime endTime,
    @NotNull @Positive BigDecimal minimumDecrement,
    String remarks) {}
