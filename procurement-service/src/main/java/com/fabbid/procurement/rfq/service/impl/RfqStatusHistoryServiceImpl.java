package com.fabbid.procurement.rfq.service.impl;

import static com.fabbid.procurement.common.util.ApiPayload.map;

import com.fabbid.procurement.rfq.dto.mapper.RfqStatusHistoryMapper;
import com.fabbid.procurement.rfq.repository.RfqStatusHistoryRepository;
import com.fabbid.procurement.rfq.service.RfqService;
import com.fabbid.procurement.rfq.service.RfqStatusHistoryService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class RfqStatusHistoryServiceImpl implements RfqStatusHistoryService {
  private final TransactionTemplate transactionTemplate;
  private final RfqStatusHistoryRepository rfqStatusHistoryRepository;
  private final RfqService rfqService;

  public RfqStatusHistoryServiceImpl(
      TransactionTemplate transactionTemplate,
      RfqStatusHistoryRepository rfqStatusHistoryRepository,
      RfqService rfqService) {
    this.transactionTemplate = transactionTemplate;
    this.rfqStatusHistoryRepository = rfqStatusHistoryRepository;
    this.rfqService = rfqService;
  }

  public Map<String, Object> history(UUID id) {
    rfqService.get(id);
    return transactionTemplate.execute(
        tx -> map("content", RfqStatusHistoryMapper.toMaps(rfqStatusHistoryRepository.findAllByRfqId(id))));
  }
}
