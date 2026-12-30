package com.fabbid.auction.bidding.dto.mapper;

import com.fabbid.auction.bidding.dto.response.AuctionParticipantResponse;
import com.fabbid.auction.bidding.entity.AuctionParticipant;
import java.util.*;

public final class AuctionParticipantMapper {
  private AuctionParticipantMapper() {}

  public static AuctionParticipantResponse toResponse(AuctionParticipant entity) {
    if (entity == null) return null;
    return new AuctionParticipantResponse(
        entity.auctionId, entity.supplierCompanyId, entity.enrolledAt, entity.participantStatus);
  }

  public static Map<String, Object> toMap(AuctionParticipant entity) {
    AuctionParticipantResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("auctionId", dto.auctionId());
    m.put("supplierCompanyId", dto.supplierCompanyId());
    m.put("enrolledAt", dto.enrolledAt());
    m.put("participantStatus", dto.participantStatus());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<AuctionParticipant> rows) {
    return rows.stream().map(AuctionParticipantMapper::toMap).toList();
  }
}
