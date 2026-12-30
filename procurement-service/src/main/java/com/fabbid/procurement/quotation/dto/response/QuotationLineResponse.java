package com.fabbid.procurement.quotation.dto.response;

import java.math.*;
import java.util.*;

public record QuotationLineResponse(
    UUID id,
    UUID quotationId,
    UUID rfqItemId,
    BigDecimal unitPrice,
    Integer leadTimeDays,
    String remarks,
    BigDecimal lineTotal,
    BigDecimal quantity,
    String itemName,
    String description) {}
