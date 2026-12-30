package com.fabbid.admin.auction.dto.response;

import com.fabbid.admin.auction.enums.AuctionStatus;
import java.math.*;
import java.time.*;
import java.util.*;

public record AuctionDetailsResponse(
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
    OffsetDateTime updatedAt,
    OffsetDateTime serverTime,
    AuctionStandingResponse standing,
    AuctionParticipantResponse participation) {}
