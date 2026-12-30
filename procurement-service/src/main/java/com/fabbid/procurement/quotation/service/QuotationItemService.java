package com.fabbid.procurement.quotation.service;

import java.util.*;

public interface QuotationItemService {
  Map<String, Object> items(UUID quotationId);
}
