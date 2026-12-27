package com.fabbid.procurement.common.dto.response;

import java.util.List;

public record ContentResponse<T>(List<T> content) {}
