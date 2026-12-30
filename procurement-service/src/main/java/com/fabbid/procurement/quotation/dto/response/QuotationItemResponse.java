package com.fabbid.procurement.quotation.dto.response;

import java.math.*;
import java.util.*;

public record QuotationItemResponse(
    UUID id,
    UUID quotationId,
    UUID rfqItemId,
    BigDecimal unitPrice,
    Integer leadTimeDays,
    String remarks) {}
