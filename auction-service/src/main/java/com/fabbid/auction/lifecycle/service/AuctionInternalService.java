package com.fabbid.auction.lifecycle.service;

import com.fabbid.auction.bidding.dto.request.ParticipantRequest;
import java.util.*;

public interface AuctionInternalService {
  Map<String, Object> byRfq(UUID id);

  Map<String, Object> snapshot(UUID id);

  Map<String, Object> enroll(UUID id, String action, ParticipantRequest request);
}
