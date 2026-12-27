package com.fabbid.procurement.quotation.dto.response;

import com.fabbid.procurement.quotation.enums.QuotationStatus;
import java.math.*;
import java.time.*;
import java.util.*;

public record QuotationDetailsResponse(
    UUID id,
    String quoteNumber,
    UUID rfqId,
    UUID supplierCompanyId,
    QuotationStatus quotationStatus,
    String remarks,
    Long version,
    OffsetDateTime submittedAt,
    OffsetDateTime updatedAt,
    List<QuotationLineResponse> items,
    BigDecimal total) {}
