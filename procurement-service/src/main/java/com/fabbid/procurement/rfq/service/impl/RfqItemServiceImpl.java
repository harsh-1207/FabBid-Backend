package com.fabbid.procurement.rfq.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.ApiPayload.map;
import static com.fabbid.procurement.common.util.RequestValidation.items;

import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.common.security.CompanyAccessPolicy;
import com.fabbid.procurement.rfq.dto.mapper.RfqItemMapper;
import com.fabbid.procurement.rfq.dto.mapper.RfqRequestMapper;
import com.fabbid.procurement.rfq.dto.request.RfqItemRequest;
import com.fabbid.procurement.rfq.entity.RfqItem;
import com.fabbid.procurement.rfq.repository.RfqDocumentRepository;
import com.fabbid.procurement.rfq.repository.RfqItemRepository;
import com.fabbid.procurement.rfq.service.RfqItemService;
import com.fabbid.procurement.rfq.service.RfqService;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class RfqItemServiceImpl implements RfqItemService {
  private final TransactionTemplate transactionTemplate;
  private final RfqDocumentRepository rfqDocumentRepository;
  private final RfqItemRepository rfqItemRepository;
  private final FileStorageService files;
  private final RfqService rfqService;

  private final CompanyAccessPolicy companyAccess;

  public RfqItemServiceImpl(TransactionTemplate transactionTemplate,
      RfqDocumentRepository rfqDocumentRepository,
      RfqItemRepository rfqItemRepository,
      FileStorageService files,
      RfqService rfqService,
      CompanyAccessPolicy companyAccess) {
    this.transactionTemplate = transactionTemplate;
    this.rfqDocumentRepository = rfqDocumentRepository;
    this.rfqItemRepository = rfqItemRepository;
    this.files = files;

    this.rfqService = rfqService;
    this.companyAccess = companyAccess;
  }

  public Map<String, Object> getItems(UUID id) {
    return map("content", rfqService.get(id).get("items"));
  }

  public Map<String, Object> addItem(UUID id, RfqItemRequest request) {
    Map<String, Object> b = RfqRequestMapper.toFields(request);
    Actor a = auth("BUYER");
    return transactionTemplate.execute(
        tx -> {
          var rfq = rfqService.own(id, a, true);
          rfqService.draft(rfq);
          RfqItem i = RfqItemMapper.toEntity(request);
          i.rfqId = id;
          rfqService.itemFields(i, b);
          rfqItemRepository.save(i);
          rfqService.recalculateBudget(rfq);
          return RfqItemMapper.toMap(i);
        });
  }

  public Map<String, Object> editItem(UUID id, UUID itemId, RfqItemRequest request) {
    Map<String, Object> b = RfqRequestMapper.toFields(request);
    Actor a = auth("BUYER");
    return transactionTemplate.execute(
        tx -> {
          var rfq = rfqService.own(id, a, true);
          rfqService.draft(rfq);
          RfqItem i = rfqService.item(id, itemId);
          rfqService.itemFields(i, b);
          rfqService.recalculateBudget(rfq);
          return RfqItemMapper.toMap(i);
        });
  }

  public void deleteItem(UUID id, UUID itemId) {
    Actor a = auth("BUYER");
    transactionTemplate.executeWithoutResult(
        tx -> {
          var rfq = rfqService.own(id, a, true);
          rfqService.draft(rfq);
          RfqItem i = rfqService.item(id, itemId);
          for (var d : rfqService.docs(i.id)) {
            String key = d.storageKey;
            FileStorageService.afterCommit(() -> files.delete(key));
            rfqDocumentRepository.delete(d);
          }
          rfqItemRepository.delete(i);
          rfqService.recalculateBudget(rfq);
        });
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }
}
