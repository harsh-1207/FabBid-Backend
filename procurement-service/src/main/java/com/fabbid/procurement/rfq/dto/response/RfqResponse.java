package com.fabbid.procurement.rfq.dto.response;

import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import java.math.*;
import java.time.*;
import java.util.*;

public record RfqResponse(
    UUID id,
    String rfqNumber,
    UUID buyerCompanyId,
    String title,
    String description,
    Industry industry,
    String currencyCode,
    OffsetDateTime quotationSubmittionDeadline,
    LocalDate expectedDeliveryDate,
    BigDecimal budgetAmount,
    String deliveryLocation,
    String termsAndConditions,
    RfqStatus rfqStatus,
    OffsetDateTime publishedAt,
    Long version,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
