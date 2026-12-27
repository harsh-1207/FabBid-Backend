package com.fabbid.admin.rfq.dto.response;

import com.fabbid.admin.rfq.enums.RfqStatus;
import java.time.*;
import java.util.*;

public record RfqStatusHistoryResponse(
    UUID id,
    UUID rfqId,
    RfqStatus previousStatus,
    RfqStatus newStatus,
    String action,
    String remarks,
    UUID changedBy,
    OffsetDateTime changedAt) {}
