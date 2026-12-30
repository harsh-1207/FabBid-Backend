package com.fabbid.auction.lifecycle.dto.response;

import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import java.math.*;
import java.time.*;
import java.util.*;

public record AuctionResponse(
    UUID id,
    String auctionNumber,
    UUID rfqId,
    OffsetDateTime startTime,
    OffsetDateTime endTime,
    BigDecimal minimumDecrement,
    String currencyCode,
    AuctionStatus auctionStatus,
    String remarks,
    Long version,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
