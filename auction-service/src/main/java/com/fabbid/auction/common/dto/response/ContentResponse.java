package com.fabbid.auction.common.dto.response;

import java.util.List;

public record ContentResponse<T>(List<T> content) {}
