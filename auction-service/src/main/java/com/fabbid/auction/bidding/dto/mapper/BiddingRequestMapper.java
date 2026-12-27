package com.fabbid.auction.bidding.dto.mapper;

import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.dto.request.ParticipantRequest;
import java.util.*;

public final class BiddingRequestMapper {
  private BiddingRequestMapper() {}

  public static Map<String, Object> toFields(ParticipantRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.supplierCompanyId() != null) m.put("supplierCompanyId", dto.supplierCompanyId());
    if (dto.quotationId() != null) m.put("quotationId", dto.quotationId());
    return m;
  }

  public static Map<String, Object> toFields(BidRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.amount() != null) m.put("amount", dto.amount());
    if (dto.idempotencyKey() != null) m.put("idempotencyKey", dto.idempotencyKey());
    return m;
  }
}
