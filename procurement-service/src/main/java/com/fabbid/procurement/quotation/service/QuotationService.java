package com.fabbid.procurement.quotation.service;

import com.fabbid.procurement.quotation.dto.request.QuotationActionRequest;
import com.fabbid.procurement.quotation.dto.request.QuotationRequest;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import java.util.*;

public interface QuotationService {
  Map<String, Object> createQuote(UUID rfqId, QuotationRequest request);

  Map<String, Object> quotes(UUID rfqId, QuotationStatus status, int page, int size);

  Map<String, Object> rfqQuotes(UUID rfqId, int page, int size);

  Map<String, Object> quote(UUID id);

  Map<String, Object> updateQuote(UUID id, QuotationRequest request);

  Map<String, Object> quoteAction(UUID id, String action, QuotationActionRequest request);

  Map<String, Object> rating(UUID id);

  Map<String, Object> supplierProfile(UUID id);

  Map<String, Object> associatedAuction(UUID id);

  Map<String, Object> quoteView(com.fabbid.procurement.quotation.entity.Quotation quotation);
}
