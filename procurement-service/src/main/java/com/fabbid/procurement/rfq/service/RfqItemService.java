package com.fabbid.procurement.rfq.service;

import com.fabbid.procurement.rfq.dto.request.RfqItemRequest;
import java.util.*;

public interface RfqItemService {
  Map<String, Object> getItems(UUID id);

  Map<String, Object> addItem(UUID id, RfqItemRequest request);

  Map<String, Object> editItem(UUID id, UUID itemId, RfqItemRequest request);

  void deleteItem(UUID id, UUID itemId);
}
