package com.fabbid.auction.bidding.dto.request;

import jakarta.validation.constraints.*;
import java.math.*;

public record BidRequest(
    @NotNull @Positive BigDecimal amount, @NotBlank @Size(max = 100) String idempotencyKey) {}
