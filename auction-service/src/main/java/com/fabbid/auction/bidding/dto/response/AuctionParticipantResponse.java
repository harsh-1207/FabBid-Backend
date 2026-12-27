package com.fabbid.auction.bidding.dto.response;

import com.fabbid.auction.bidding.enums.ParticipantStatus;
import java.time.*;
import java.util.*;

public record AuctionParticipantResponse(
    UUID auctionId,
    UUID supplierCompanyId,
    OffsetDateTime enrolledAt,
    ParticipantStatus participantStatus) {}
