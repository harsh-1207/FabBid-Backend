package com.fabbid.procurement.quotation.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;

import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.procurement.quotation.dto.request.QuotationActionRequest;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import com.fabbid.procurement.quotation.service.AdminQuotationService;
import com.fabbid.procurement.quotation.service.QuotationService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class AdminQuotationServiceImpl implements AdminQuotationService {
  private final QuotationService quotationService;

  public AdminQuotationServiceImpl(QuotationService quotationService) {
    this.quotationService = quotationService;
  }

  @Override
  public Map<String, Object> list(UUID rfqId, QuotationStatus status, int page, int size) {
    Actor.current().role("ADMIN");
    return quotationService.quotes(rfqId, status, page, size);
  }

  @Override
  public Map<String, Object> detail(UUID id) {
    Actor.current().role("ADMIN");
    return quotationService.quote(id);
  }

  @Override
  public Map<String, Object> changeStatus(UUID id, ChangeQuotationStatusRequest request) {
    Actor.current().role("ADMIN");
    String action =
        switch (request.status()) {
          case DRAFT -> "reject";
          case WITHDRAWN -> "withdraw";
          case SUBMITTED -> "submit";
          case ACCEPTED -> throw conflict("Only auction finalization can accept a quotation");
        };
    return quotationService.quoteAction(
        id, action, new QuotationActionRequest(request.version(), request.reason(), null));
  }
}
