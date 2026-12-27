package com.fabbid.auction.lifecycle.dto.request;

import java.math.*;
import java.time.*;
import java.util.*;

public record FinalizeAuctionRequest(
    UUID expectedWinnerQuotationId,
    BigDecimal expectedFinalAmount,
    String deliveryAddress,
    LocalDate expectedDeliveryDate) {}
