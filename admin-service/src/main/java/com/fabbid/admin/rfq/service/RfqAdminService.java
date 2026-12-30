package com.fabbid.admin.rfq.service;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.admin.rfq.dto.request.RfqRequest;
import com.fabbid.admin.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqResponse;
import com.fabbid.admin.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.admin.rfq.enums.RfqStatus;
import java.util.*;

public interface RfqAdminService {
  PageResponse<RfqResponse> list(RfqStatus status, Industry industry, String q, int page, int size);

  RfqDetailsResponse detail(UUID id);

  ContentResponse<RfqItemDetailsResponse> items(UUID id);

  ContentResponse<RfqStatusHistoryResponse> history(UUID id);

  RfqDetailsResponse update(UUID id, RfqRequest request);

  RfqDetailsResponse changeStatus(UUID id, ChangeRfqStatusRequest request);
}
