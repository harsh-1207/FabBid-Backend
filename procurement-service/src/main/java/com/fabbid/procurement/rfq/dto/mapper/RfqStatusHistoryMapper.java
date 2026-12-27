package com.fabbid.procurement.rfq.dto.mapper;

import com.fabbid.procurement.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.procurement.rfq.entity.RfqStatusHistory;
import java.util.*;

public final class RfqStatusHistoryMapper {
  private RfqStatusHistoryMapper() {}

  public static RfqStatusHistoryResponse toResponse(RfqStatusHistory entity) {
    if (entity == null) return null;
    return new RfqStatusHistoryResponse(
        entity.id,
        entity.rfqId,
        entity.previousStatus,
        entity.newStatus,
        entity.action,
        entity.remarks,
        entity.changedBy,
        entity.changedAt);
  }

  public static Map<String, Object> toMap(RfqStatusHistory entity) {
    RfqStatusHistoryResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("rfqId", dto.rfqId());
    m.put("previousStatus", dto.previousStatus());
    m.put("newStatus", dto.newStatus());
    m.put("action", dto.action());
    m.put("remarks", dto.remarks());
    m.put("changedBy", dto.changedBy());
    m.put("changedAt", dto.changedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<RfqStatusHistory> rows) {
    return rows.stream().map(RfqStatusHistoryMapper::toMap).toList();
  }
}
