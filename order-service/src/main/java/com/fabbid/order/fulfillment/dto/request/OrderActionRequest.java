package com.fabbid.order.fulfillment.dto.request;

import java.time.*;

public record OrderActionRequest(
    Long version, String remarks, String reason, LocalDate expectedCompletionDate) {}
