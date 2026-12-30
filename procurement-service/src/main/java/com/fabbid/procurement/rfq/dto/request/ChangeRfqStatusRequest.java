package com.fabbid.procurement.rfq.dto.request;

import com.fabbid.procurement.rfq.enums.RfqStatus;
import jakarta.validation.constraints.*;

public record ChangeRfqStatusRequest(
    @NotNull RfqStatus status, @NotBlank @Size(max = 1000) String reason, Long version) {}
