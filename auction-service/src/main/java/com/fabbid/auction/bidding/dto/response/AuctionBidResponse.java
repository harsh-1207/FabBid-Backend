package com.fabbid.auction.bidding.dto.response;

import java.math.*;
import java.time.*;
import java.util.*;

public record AuctionBidResponse(
    UUID id,
    UUID auctionId,
    UUID supplierCompanyId,
    BigDecimal amount,
    OffsetDateTime submittedAt,
    Boolean isValid,
    String rejectionReason,
    String idempotencyKey) {}
