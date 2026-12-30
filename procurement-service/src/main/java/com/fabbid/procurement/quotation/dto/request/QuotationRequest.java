package com.fabbid.procurement.quotation.dto.request;

import jakarta.validation.Valid;
import java.util.*;

public record QuotationRequest(
    String remarks, @Valid List<QuotationItemRequest> items, Long version) {}
