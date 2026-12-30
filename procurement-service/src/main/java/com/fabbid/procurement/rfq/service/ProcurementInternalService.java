package com.fabbid.procurement.rfq.service;

import com.fabbid.procurement.rfq.dto.request.AuctionSyncRequest;
import java.util.*;

public interface ProcurementInternalService {
  Map<String, Object> snapshot(UUID id);

  Map<String, Object> snapshotQuotes(UUID id);

  Map<String, Object> sync(UUID id, String action, AuctionSyncRequest request);
}
