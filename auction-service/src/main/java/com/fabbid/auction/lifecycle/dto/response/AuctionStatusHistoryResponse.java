package com.fabbid.auction.lifecycle.dto.response;

import com.fabbid.auction.lifecycle.enums.AuctionAction;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import java.time.*;
import java.util.*;

public record AuctionStatusHistoryResponse(
    UUID id,
    UUID auctionId,
    AuctionStatus previousStatus,
    AuctionStatus newStatus,
    AuctionAction action,
    String remarks,
    UUID changedBy,
    OffsetDateTime changedAt) {}
