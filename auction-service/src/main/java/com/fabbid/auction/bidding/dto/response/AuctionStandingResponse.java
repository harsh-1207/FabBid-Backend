package com.fabbid.auction.bidding.dto.response;

import java.math.*;
import java.util.*;

public record AuctionStandingResponse(
    List<Map<String, Object>> content,
    Integer ownRank,
    BigDecimal ownAmount,
    BigDecimal bestAmount,
    BigDecimal nextMaximumAmount,
    Integer participantCount) {}
