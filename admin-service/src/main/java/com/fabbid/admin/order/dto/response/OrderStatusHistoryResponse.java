package com.fabbid.admin.order.dto.response;

import com.fabbid.admin.order.enums.OrderStatus;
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
