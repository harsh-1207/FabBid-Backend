package com.fabbid.order.fulfillment.service.impl;

import static com.fabbid.order.common.exception.ApiException.*;
import static com.fabbid.order.common.util.ApiPayload.map;

import com.fabbid.order.common.security.Actor;
import com.fabbid.order.common.security.CompanyAccessPolicy;
import com.fabbid.order.fulfillment.dto.mapper.ProductionTrackingMapper;
import com.fabbid.order.fulfillment.entity.ProductionTracking;
import com.fabbid.order.fulfillment.repository.ProductionTrackingRepository;
import com.fabbid.order.fulfillment.service.ProductionTrackingService;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class ProductionTrackingServiceImpl implements ProductionTrackingService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;

  private final CompanyAccessPolicy companyAccess;
  private final ProductionTrackingRepository productionTrackingRepository;
  private final PurchaseOrderService purchaseOrderService;

  public ProductionTrackingServiceImpl(TransactionTemplate transactionTemplate,
      CompanyAccessPolicy companyAccess,
      ProductionTrackingRepository productionTrackingRepository,
      PurchaseOrderService purchaseOrderService) {
    this.transactionTemplate = transactionTemplate;
    this.companyAccess = companyAccess;
    this.productionTrackingRepository = productionTrackingRepository;
    this.purchaseOrderService = purchaseOrderService;
  }

  public Map<String, Object> production(UUID id) {
    Actor a = auth("BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(
        tx -> {
          purchaseOrderService.own(id, a, false);
          return map("production", ProductionTrackingMapper.toMap(tracking(id)));
        });
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  private ProductionTracking tracking(UUID id) {
    return productionTrackingRepository.findFirstByPurchaseOrderId(id);
  }
}
