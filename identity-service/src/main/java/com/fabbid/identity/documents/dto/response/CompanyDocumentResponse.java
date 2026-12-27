package com.fabbid.identity.documents.dto.response;

import com.fabbid.identity.documents.enums.CompanyDocumentType;
import com.fabbid.identity.documents.enums.DocumentStatus;
import java.time.*;
import java.util.*;

public record CompanyDocumentResponse(
    UUID id,
    UUID companyId,
    CompanyDocumentType documentType,
    Object fileMetadata,
    DocumentStatus documentStatus,
    OffsetDateTime uploadedAt,
    UUID reviewedBy,
    OffsetDateTime reviewedAt,
    String reviewRemarks,
    Long version) {}
