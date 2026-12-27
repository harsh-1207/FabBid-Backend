package com.fabbid.order.purchaseorder.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record CreateOrderRequest(
    @NotNull UUID auctionId,
    @NotNull UUID buyerCompanyId,
    String deliveryAddress,
    LocalDate expectedDeliveryDate) {}
