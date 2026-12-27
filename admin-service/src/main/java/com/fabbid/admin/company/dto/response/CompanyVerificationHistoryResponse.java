package com.fabbid.admin.company.dto.response;

import com.fabbid.admin.company.enums.VerificationStatus;
import java.time.*;
import java.util.*;

public record CompanyVerificationHistoryResponse(
    UUID id,
    UUID companyId,
    VerificationStatus previousStatus,
    VerificationStatus newStatus,
    String action,
    String remarks,
    UUID changedBy,
    OffsetDateTime changedAt) {}
