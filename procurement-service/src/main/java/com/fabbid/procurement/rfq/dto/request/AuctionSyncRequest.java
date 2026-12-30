package com.fabbid.procurement.rfq.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AuctionSyncRequest(@NotNull UUID auctionId, String reason, String remarks) {}
