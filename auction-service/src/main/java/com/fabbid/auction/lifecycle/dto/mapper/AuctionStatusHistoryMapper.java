package com.fabbid.auction.lifecycle.dto.mapper;

import com.fabbid.auction.lifecycle.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.auction.lifecycle.entity.AuctionStatusHistory;
import java.util.*;

public final class AuctionStatusHistoryMapper {
  private AuctionStatusHistoryMapper() {}

  public static AuctionStatusHistoryResponse toResponse(AuctionStatusHistory entity) {
    if (entity == null) return null;
    return new AuctionStatusHistoryResponse(
        entity.id,
        entity.auctionId,
        entity.previousStatus,
        entity.newStatus,
        entity.action,
        entity.remarks,
        entity.changedBy,
        entity.changedAt);
  }

  public static Map<String, Object> toMap(AuctionStatusHistory entity) {
    AuctionStatusHistoryResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("auctionId", dto.auctionId());
    m.put("previousStatus", dto.previousStatus());
    m.put("newStatus", dto.newStatus());
    m.put("action", dto.action());
    m.put("remarks", dto.remarks());
    m.put("changedBy", dto.changedBy());
    m.put("changedAt", dto.changedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<AuctionStatusHistory> rows) {
    return rows.stream().map(AuctionStatusHistoryMapper::toMap).toList();
  }
}
