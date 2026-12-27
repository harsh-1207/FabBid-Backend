package com.fabbid.procurement.rfq.service;

import com.fabbid.procurement.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import java.util.*;

public interface AdminRfqService {
  Map<String, Object> list(RfqStatus status, Industry industry, String q, int page, int size);

  Map<String, Object> detail(UUID id);

  Map<String, Object> items(UUID id);

  Map<String, Object> history(UUID id);

  Map<String, Object> update(UUID id, RfqRequest request);

  Map<String, Object> changeStatus(UUID id, ChangeRfqStatusRequest request);
}
