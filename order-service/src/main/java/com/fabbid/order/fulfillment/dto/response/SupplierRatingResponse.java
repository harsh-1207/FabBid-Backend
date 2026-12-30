package com.fabbid.order.fulfillment.dto.response;

import java.math.*;

public record SupplierRatingResponse(
    long count,
    BigDecimal averageOverall,
    BigDecimal averageProductQuality,
    BigDecimal averageDeliveryTimeliness,
    BigDecimal averageCommunication,
    BigDecimal averageServiceEfficiency) {}
