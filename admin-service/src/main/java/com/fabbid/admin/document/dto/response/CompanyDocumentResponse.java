package com.fabbid.admin.document.dto.response;

import com.fabbid.admin.document.enums.DocumentStatus;
import java.time.*;
import java.util.*;

public record CompanyDocumentResponse(
    UUID id,
    UUID companyId,
    String documentType,
    Object fileMetadata,
    DocumentStatus documentStatus,
    OffsetDateTime uploadedAt,
    UUID reviewedBy,
    OffsetDateTime reviewedAt,
    String reviewRemarks,
    Long version) {}
