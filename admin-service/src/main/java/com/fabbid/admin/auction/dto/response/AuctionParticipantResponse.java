package com.fabbid.admin.auction.dto.response;

import java.time.*;
import java.util.*;

public record AuctionParticipantResponse(
    UUID auctionId, UUID supplierCompanyId, OffsetDateTime enrolledAt, String participantStatus) {}
