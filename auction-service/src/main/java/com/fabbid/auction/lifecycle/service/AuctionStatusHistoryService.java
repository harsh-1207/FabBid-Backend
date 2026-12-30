package com.fabbid.auction.lifecycle.service;

import java.util.*;

public interface AuctionStatusHistoryService {
  Map<String, Object> history(UUID id);
}
