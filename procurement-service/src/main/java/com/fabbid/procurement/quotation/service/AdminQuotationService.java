package com.fabbid.procurement.quotation.service;

import com.fabbid.procurement.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import java.util.*;

public interface AdminQuotationService {
  Map<String, Object> list(UUID rfqId, QuotationStatus status, int page, int size);

  Map<String, Object> detail(UUID id);

  Map<String, Object> changeStatus(UUID id, ChangeQuotationStatusRequest request);
}
