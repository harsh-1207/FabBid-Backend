package com.fabbid.identity.companies.dto.response;

import com.fabbid.identity.companies.enums.CompanyVerificationAction;
import com.fabbid.identity.companies.enums.VerificationStatus;
import java.time.*;
import java.util.*;

public record CompanyVerificationHistoryResponse(
    UUID id,
    UUID companyId,
    VerificationStatus previousStatus,
    VerificationStatus newStatus,
    CompanyVerificationAction action,
    String remarks,
    UUID changedBy,
    OffsetDateTime changedAt) {}
