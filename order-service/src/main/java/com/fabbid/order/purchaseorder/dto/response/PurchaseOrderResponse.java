package com.fabbid.order.purchaseorder.dto.response;

import com.fabbid.order.purchaseorder.enums.OrderStatus;
import java.math.*;
import java.time.*;
import java.util.*;

public record PurchaseOrderResponse(
    UUID id,
    String poNumber,
    UUID buyerCompanyId,
    UUID supplierCompanyId,
    UUID rfqId,
    UUID quotationId,
    UUID auctionId,
    LocalDate orderDate,
    LocalDate expectedDeliveryDate,
    String deliveryAddress,
    BigDecimal totalValue,
    String currencyCode,
    OrderStatus orderStatus,
    Long version,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
