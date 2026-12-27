package com.fabbid.order.purchaseorder.dto.response;

import java.math.*;
import java.util.*;

public record PoItemResponse(
    UUID id,
    UUID purchaseOrderId,
    UUID rfqItemId,
    String itemName,
    String description,
    BigDecimal quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice) {}
