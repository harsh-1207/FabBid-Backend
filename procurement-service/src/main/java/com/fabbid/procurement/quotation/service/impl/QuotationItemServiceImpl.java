package com.fabbid.procurement.quotation.service.impl;

import com.fabbid.procurement.quotation.service.QuotationItemService;
import com.fabbid.procurement.quotation.service.QuotationService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class QuotationItemServiceImpl implements QuotationItemService {
  private final QuotationService quotationService;

  public QuotationItemServiceImpl(QuotationService quotationService) {
    this.quotationService = quotationService;
  }

  public Map<String, Object> items(UUID quotationId) {
    return Map.of("content", quotationService.quote(quotationId).get("items"));
  }
}
