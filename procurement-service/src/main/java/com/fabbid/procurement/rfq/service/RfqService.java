package com.fabbid.procurement.rfq.service;

import static com.fabbid.procurement.common.exception.ApiException.*;

import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.rfq.dto.request.CancelRfqRequest;
import com.fabbid.procurement.rfq.dto.request.PublishRfqRequest;
import com.fabbid.procurement.rfq.dto.request.RfqDeadlineRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.entity.Rfq;
import com.fabbid.procurement.rfq.entity.RfqDocument;
import com.fabbid.procurement.rfq.entity.RfqItem;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqAction;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import java.math.*;
import java.time.*;
import java.util.*;

public interface RfqService {
  Map<String, Object> create(RfqRequest request);

  Map<String, Object> list(RfqStatus status, Industry industry, String q, int page, int size);

  Map<String, Object> get(UUID id);

  Map<String, Object> update(UUID id, RfqRequest request);

  Map<String, Object> updateDeadline(UUID id, RfqDeadlineRequest request);

  Map<String, Object> publish(UUID id, PublishRfqRequest request);

  Map<String, Object> cancel(UUID id, CancelRfqRequest request);

  void closeDue();

  Map<String, Object> detail(Rfq r);

  List<RfqDocument> docs(UUID id);

  void recalculateBudget(com.fabbid.procurement.rfq.entity.Rfq r);

  void draft(Rfq r);

  RfqItem item(UUID rfq, UUID id);

  void itemFields(RfqItem i, Map<String, Object> b);

  List<RfqItem> lines(UUID id);

  void openForQuote(Rfq r, Map<String, Object> eligible);

  Rfq own(UUID id, Actor a, boolean lock);

  void transition(Rfq r, RfqStatus next, RfqAction action, UUID actor, String remarks);
}
