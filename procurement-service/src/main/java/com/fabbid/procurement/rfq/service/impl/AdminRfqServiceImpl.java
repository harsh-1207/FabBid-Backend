package com.fabbid.procurement.rfq.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.BusinessValues.now;
import static com.fabbid.procurement.common.util.RequestValidation.items;

import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.rfq.dto.request.CancelRfqRequest;
import com.fabbid.procurement.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.procurement.rfq.dto.request.PublishRfqRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqAction;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import com.fabbid.procurement.rfq.repository.RfqRepository;
import com.fabbid.procurement.rfq.service.AdminRfqService;
import com.fabbid.procurement.rfq.service.RfqItemService;
import com.fabbid.procurement.rfq.service.RfqService;
import com.fabbid.procurement.rfq.service.RfqStatusHistoryService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AdminRfqServiceImpl implements AdminRfqService {
  @PersistenceContext private EntityManager entityManager;

  private final RfqService rfqService;
  private final RfqItemService itemService;
  private final RfqStatusHistoryService historyService;
  private final RfqRepository rfqRepository;
  private final TransactionTemplate transactionTemplate;

  public AdminRfqServiceImpl(RfqService rfqService,
      RfqItemService itemService,
      RfqStatusHistoryService historyService,
      RfqRepository rfqRepository,
      TransactionTemplate transactionTemplate) {
    this.rfqService = rfqService;
    this.itemService = itemService;
    this.historyService = historyService;
    this.rfqRepository = rfqRepository;

    this.transactionTemplate = transactionTemplate;
  }

  @Override
  public Map<String, Object> list(
      RfqStatus status, Industry industry, String q, int page, int size) {
    Actor.current().role("ADMIN");
    return rfqService.list(status, industry, q, page, size);
  }

  @Override
  public Map<String, Object> detail(UUID id) {
    Actor.current().role("ADMIN");
    return rfqService.get(id);
  }

  @Override
  public Map<String, Object> items(UUID id) {
    Actor.current().role("ADMIN");
    return itemService.getItems(id);
  }

  @Override
  public Map<String, Object> history(UUID id) {
    Actor.current().role("ADMIN");
    return historyService.history(id);
  }

  @Override
  public Map<String, Object> update(UUID id, RfqRequest request) {
    Actor.current().role("ADMIN");
    return rfqService.update(id, request);
  }

  @Override
  public Map<String, Object> changeStatus(UUID id, ChangeRfqStatusRequest request) {
    Actor.current().role("ADMIN");
    switch (request.status()) {
      case PUBLISHED:
        return rfqService.publish(id, new PublishRfqRequest(request.version(), request.reason()));
      case CANCELLED:
        return rfqService.cancel(
            id, new CancelRfqRequest(request.version(), request.reason(), null));
      case CLOSED:
        return transactionTemplate.execute(
            tx -> {
              var row = rfqRepository.findLockedById(id).orElseThrow(ApiException::notFound);
              state(
                  row.rfqStatus == RfqStatus.OPEN
                      && !now().isBefore(row.quotationSubmittionDeadline),
                  "RFQ can close only after quotation deadline");
              if (request.version() != null)
                state(request.version().equals(row.version), "Stale version");
              rfqService.transition(
                  row,
                  RfqStatus.CLOSED,
                  RfqAction.AUTO_CLOSED,
                  Actor.current().id(),
                  request.reason());
              entityManager.flush();
              return rfqService.detail(row);
            });
      default:
        throw conflict("Status is managed by auction or order lifecycle");
    }
  }


}
