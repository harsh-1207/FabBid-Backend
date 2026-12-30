package com.fabbid.auction.lifecycle.dto.mapper;

import com.fabbid.auction.lifecycle.dto.request.ScheduleAuctionRequest;
import com.fabbid.auction.lifecycle.dto.response.AuctionResponse;
import com.fabbid.auction.lifecycle.entity.Auction;
import java.util.*;

public final class AuctionMapper {
  private AuctionMapper() {}

  public static AuctionResponse toResponse(Auction entity) {
    if (entity == null) return null;
    return new AuctionResponse(
        entity.id,
        entity.auctionNumber,
        entity.rfqId,
        entity.startTime,
        entity.endTime,
        entity.minimumDecrement,
        entity.currencyCode,
        entity.auctionStatus,
        entity.remarks,
        entity.version,
        entity.createdAt,
        entity.updatedAt);
  }

  public static Auction toEntity(ScheduleAuctionRequest request) {
    Auction auction = new Auction();
    auction.rfqId = request.rfqId();
    auction.startTime = request.startTime();
    auction.endTime = request.endTime();
    auction.minimumDecrement = request.minimumDecrement();
    auction.remarks = request.remarks();
    return auction;
  }

  public static Map<String, Object> toMap(Auction entity) {
    AuctionResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("auctionNumber", dto.auctionNumber());
    m.put("rfqId", dto.rfqId());
    m.put("startTime", dto.startTime());
    m.put("endTime", dto.endTime());
    m.put("minimumDecrement", dto.minimumDecrement());
    m.put("currencyCode", dto.currencyCode());
    m.put("auctionStatus", dto.auctionStatus());
    m.put("remarks", dto.remarks());
    m.put("version", dto.version());
    m.put("createdAt", dto.createdAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<Auction> rows) {
    return rows.stream().map(AuctionMapper::toMap).toList();
  }
}
