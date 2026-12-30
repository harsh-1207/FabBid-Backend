package com.fabbid.auction.lifecycle.dto.mapper;

import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.FinalizeAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.ScheduleAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import java.util.*;

public final class LifecycleRequestMapper {
  private LifecycleRequestMapper() {}

  public static Map<String, Object> toFields(ScheduleAuctionRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.rfqId() != null) m.put("rfqId", dto.rfqId());
    if (dto.startTime() != null) m.put("startTime", dto.startTime());
    if (dto.endTime() != null) m.put("endTime", dto.endTime());
    if (dto.minimumDecrement() != null) m.put("minimumDecrement", dto.minimumDecrement());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }

  public static Map<String, Object> toFields(UpdateAuctionRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.startTime() != null) m.put("startTime", dto.startTime());
    if (dto.endTime() != null) m.put("endTime", dto.endTime());
    if (dto.minimumDecrement() != null) m.put("minimumDecrement", dto.minimumDecrement());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    if (dto.version() != null) m.put("version", dto.version());
    return m;
  }

  public static Map<String, Object> toFields(CancelAuctionRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.version() != null) m.put("version", dto.version());
    if (dto.reason() != null) m.put("reason", dto.reason());
    if (dto.remarks() != null) m.put("remarks", dto.remarks());
    return m;
  }

  public static Map<String, Object> toFields(FinalizeAuctionRequest dto) {
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    if (dto.expectedWinnerQuotationId() != null)
      m.put("expectedWinnerQuotationId", dto.expectedWinnerQuotationId());
    if (dto.expectedFinalAmount() != null) m.put("expectedFinalAmount", dto.expectedFinalAmount());
    if (dto.deliveryAddress() != null) m.put("deliveryAddress", dto.deliveryAddress());
    if (dto.expectedDeliveryDate() != null)
      m.put("expectedDeliveryDate", dto.expectedDeliveryDate());
    return m;
  }
}
