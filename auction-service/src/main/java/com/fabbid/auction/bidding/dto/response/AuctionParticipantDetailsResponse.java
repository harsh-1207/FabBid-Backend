package com.fabbid.auction.bidding.dto.response;

import com.fabbid.auction.bidding.enums.ParticipantStatus;
import java.time.*;
import java.util.*;

public record AuctionParticipantDetailsResponse(
    UUID auctionId,
    UUID supplierCompanyId,
    OffsetDateTime enrolledAt,
    ParticipantStatus participantStatus,
    @com.fasterxml.jackson.annotation.JsonInclude(
            com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        String supplierName) {}
