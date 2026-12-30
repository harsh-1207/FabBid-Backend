package com.fabbid.auction.bidding.dto.mapper;

import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.dto.response.AuctionBidResponse;
import com.fabbid.auction.bidding.entity.AuctionBid;
import java.util.*;

public final class AuctionBidMapper {
  private AuctionBidMapper() {}

  public static AuctionBidResponse toResponse(AuctionBid entity) {
    if (entity == null) return null;
    return new AuctionBidResponse(
        entity.id,
        entity.auctionId,
        entity.supplierCompanyId,
        entity.amount,
        entity.submittedAt,
        entity.isValid,
        entity.rejectionReason,
        entity.idempotencyKey);
  }

  public static AuctionBid toEntity(BidRequest request) {
    AuctionBid bid = new AuctionBid();
    bid.amount = request.amount();
    bid.idempotencyKey = request.idempotencyKey();
    return bid;
  }

  public static Map<String, Object> toMap(AuctionBid entity) {
    AuctionBidResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("auctionId", dto.auctionId());
    m.put("supplierCompanyId", dto.supplierCompanyId());
    m.put("amount", dto.amount());
    m.put("submittedAt", dto.submittedAt());
    m.put("isValid", dto.isValid());
    m.put("rejectionReason", dto.rejectionReason());
    m.put("idempotencyKey", dto.idempotencyKey());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<AuctionBid> rows) {
    return rows.stream().map(AuctionBidMapper::toMap).toList();
  }
}
