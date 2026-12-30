package com.fabbid.order.purchaseorder.dto.response;

import java.util.List;

public record ContentResponse<T>(List<T> content) {}
