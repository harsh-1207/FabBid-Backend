package com.fabbid.order.purchaseorder.service.impl;

import static com.fabbid.order.common.exception.ApiException.*;
import static com.fabbid.order.common.util.ApiPayload.map;

import com.fabbid.order.common.security.Actor;
import com.fabbid.order.common.security.CompanyAccessPolicy;
import com.fabbid.order.purchaseorder.dto.mapper.OrderStatusHistoryMapper;
import com.fabbid.order.purchaseorder.repository.OrderStatusHistoryRepository;
import com.fabbid.order.purchaseorder.service.OrderStatusHistoryService;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import java.math.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class OrderStatusHistoryServiceImpl implements OrderStatusHistoryService {
  private final TransactionTemplate transactionTemplate;
  private final OrderStatusHistoryRepository orderStatusHistoryRepository;

  private final CompanyAccessPolicy companyAccess;
  private final PurchaseOrderService purchaseOrderService;

  public OrderStatusHistoryServiceImpl(TransactionTemplate transactionTemplate,
      OrderStatusHistoryRepository orderStatusHistoryRepository,
      CompanyAccessPolicy companyAccess,
      PurchaseOrderService purchaseOrderService) {
    this.transactionTemplate = transactionTemplate;
    this.orderStatusHistoryRepository = orderStatusHistoryRepository;
    this.companyAccess = companyAccess;
    this.purchaseOrderService = purchaseOrderService;
  }

  public Map<String, Object> history(UUID id) {
    Actor a = auth("BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(
        tx -> {
          purchaseOrderService.own(id, a, false);
          return map("content", OrderStatusHistoryMapper.toMaps(orderStatusHistoryRepository.findAllByPurchaseOrderId(id)));
        });
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }
}
