package com.fabbid.auction.bidding.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

public record AuctionOffer(
      UUID supplier,
      UUID quote,
      BigDecimal original,
      BigDecimal current,
      OffsetDateTime submitted,
      UUID bid,
      Map<String, Object> source) {}
