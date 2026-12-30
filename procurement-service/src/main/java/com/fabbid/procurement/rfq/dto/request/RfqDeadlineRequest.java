package com.fabbid.procurement.rfq.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record RfqDeadlineRequest(@NotNull OffsetDateTime quotationSubmittionDeadline, Long version) {}
