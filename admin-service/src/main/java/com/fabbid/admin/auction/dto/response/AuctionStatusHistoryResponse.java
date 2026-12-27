package com.fabbid.admin.auction.dto.response;

import com.fabbid.admin.auction.enums.AuctionStatus;
import java.time.*;
import java.util.*;

public record AuctionStatusHistoryResponse(
    UUID id,
    UUID auctionId,
    AuctionStatus previousStatus,
    AuctionStatus newStatus,
    String action,
    String remarks,
    UUID changedBy,
    OffsetDateTime changedAt) {}
