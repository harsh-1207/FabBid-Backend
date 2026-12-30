package com.fabbid.auction.bidding.dto.request;

import jakarta.validation.constraints.*;
import java.util.*;

public record ParticipantRequest(@NotNull UUID supplierCompanyId, @NotNull UUID quotationId) {}
