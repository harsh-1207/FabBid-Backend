package com.fabbid.admin.dashboard.dto.response;

import java.util.Map;

public record DashboardResponse(
    Map<String, Long> companies,
    Map<String, Long> companyVerification,
    Map<String, Long> rfqs,
    Map<String, Long> quotations,
    Map<String, Long> auctions,
    Map<String, Long> orders) {}
