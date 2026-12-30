package com.fabbid.order.fulfillment.service;

import java.util.*;

public interface ProductionTrackingService {
  Map<String, Object> production(UUID id);
}
