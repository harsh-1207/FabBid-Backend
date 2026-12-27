package com.fabbid.procurement.rfq.dto.response;

import com.fabbid.procurement.rfq.enums.RfqDocumentType;
import java.time.*;
import java.util.*;

public record RfqDocumentResponse(
    UUID id,
    UUID rfqItemId,
    RfqDocumentType documentType,
    Object fileMetadata,
    OffsetDateTime uploadedAt) {}
