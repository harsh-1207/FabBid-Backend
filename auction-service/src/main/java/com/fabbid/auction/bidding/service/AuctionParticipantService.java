package com.fabbid.auction.bidding.service;

import java.util.*;

public interface AuctionParticipantService {
  Map<String, Object> participants(UUID id);

  Map<String, Object> join(UUID id);
}
