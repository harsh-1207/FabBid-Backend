package com.fabbid.admin.auction.dto.response;

import java.time.*;
import java.util.*;

public record AuctionParticipantDetailsResponse(
    UUID auctionId,
    UUID supplierCompanyId,
    OffsetDateTime enrolledAt,
    String participantStatus,
    @com.fasterxml.jackson.annotation.JsonInclude(
            com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        String supplierName) {}
