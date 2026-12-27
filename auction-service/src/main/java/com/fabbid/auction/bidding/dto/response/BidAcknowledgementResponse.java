package com.fabbid.auction.bidding.dto.response;

import java.math.*;
import java.time.*;
import java.util.*;

public record BidAcknowledgementResponse(
    UUID bidId,
    UUID auctionId,
    boolean accepted,
    BigDecimal amount,
    OffsetDateTime submittedAt,
    String idempotencyKey,
    BigDecimal currentBestAmount,
    BigDecimal nextMaximumAmount) {}
