package com.fabbid.procurement.rfq.service;

import java.util.*;

public interface RfqStatusHistoryService {
  Map<String, Object> history(UUID id);
}
