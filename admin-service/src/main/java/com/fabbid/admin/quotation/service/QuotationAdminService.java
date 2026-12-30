package com.fabbid.admin.quotation.service;

import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.admin.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.admin.quotation.enums.QuotationStatus;
import java.util.*;

public interface QuotationAdminService {
  PageResponse<QuotationDetailsResponse> list(UUID rfqId, QuotationStatus status, int page, int size);

  QuotationDetailsResponse detail(UUID id);

  QuotationDetailsResponse changeStatus(UUID id, ChangeQuotationStatusRequest request);
}
