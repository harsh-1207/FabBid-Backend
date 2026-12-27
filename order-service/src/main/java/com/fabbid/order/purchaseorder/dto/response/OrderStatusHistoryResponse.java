package com.fabbid.order.purchaseorder.dto.response;

import com.fabbid.order.purchaseorder.enums.OrderStatus;
import java.time.*;
import java.util.*;

public record OrderStatusHistoryResponse(
    UUID id,
    UUID purchaseOrderId,
    OrderStatus previousStatus,
    OrderStatus newStatus,
    String remarks,
    UUID changedBy,
    OffsetDateTime changedAt) {}
