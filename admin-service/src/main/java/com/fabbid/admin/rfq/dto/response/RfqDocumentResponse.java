package com.fabbid.admin.rfq.dto.response;

import java.time.*;
import java.util.*;

public record RfqDocumentResponse(
    UUID id, UUID rfqItemId, String documentType, Object fileMetadata, OffsetDateTime uploadedAt) {}
