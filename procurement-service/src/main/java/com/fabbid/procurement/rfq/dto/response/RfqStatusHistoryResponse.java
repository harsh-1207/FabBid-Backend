package com.fabbid.procurement.rfq.dto.response;

import com.fabbid.procurement.rfq.enums.RfqAction;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import java.time.*;
import java.util.*;

public record RfqStatusHistoryResponse(
    UUID id,
    UUID rfqId,
    RfqStatus previousStatus,
    RfqStatus newStatus,
    RfqAction action,
    String remarks,
    UUID changedBy,
    OffsetDateTime changedAt) {}
