package com.fabbid.order.purchaseorder.service.impl;

import static com.fabbid.order.common.exception.ApiException.*;
import static com.fabbid.order.common.util.ApiPayload.map;
import static com.fabbid.order.common.util.ApiPayload.page;
import static com.fabbid.order.common.util.BusinessValues.now;

import com.fabbid.order.common.exception.ApiException;
import com.fabbid.order.common.security.Actor;
import com.fabbid.order.common.security.CompanyAccessPolicy;
import com.fabbid.order.fulfillment.dto.mapper.ProductionTrackingMapper;
import com.fabbid.order.fulfillment.entity.ProductionTracking;
import com.fabbid.order.fulfillment.repository.ProductionTrackingRepository;
import com.fabbid.order.purchaseorder.dto.mapper.PoItemMapper;
import com.fabbid.order.purchaseorder.dto.mapper.PurchaseOrderMapper;
import com.fabbid.order.purchaseorder.entity.OrderStatusHistory;
import com.fabbid.order.purchaseorder.entity.PoItem;
import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.repository.OrderStatusHistoryRepository;
import com.fabbid.order.purchaseorder.repository.PoItemRepository;
import com.fabbid.order.purchaseorder.repository.PurchaseOrderRepository;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import java.math.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {
  private final TransactionTemplate transactionTemplate;
  private final PurchaseOrderRepository purchaseOrderRepository;

  private final CompanyAccessPolicy companyAccess;
  private final PoItemRepository poItemRepository;
  private final ProductionTrackingRepository productionTrackingRepository;
  private final OrderStatusHistoryRepository orderStatusHistoryRepository;

  public PurchaseOrderServiceImpl(TransactionTemplate transactionTemplate,
      PurchaseOrderRepository purchaseOrderRepository,
      CompanyAccessPolicy companyAccess,
      PoItemRepository poItemRepository,
      ProductionTrackingRepository productionTrackingRepository,
      OrderStatusHistoryRepository orderStatusHistoryRepository) {
    this.transactionTemplate = transactionTemplate;
    this.purchaseOrderRepository = purchaseOrderRepository;
    this.companyAccess = companyAccess;
    this.poItemRepository = poItemRepository;
    this.productionTrackingRepository = productionTrackingRepository;
    this.orderStatusHistoryRepository = orderStatusHistoryRepository;
  }

  public Map<String, Object> list(OrderStatus status, String q, int page, int size) {
    Actor a = auth("BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(
        tx ->
            page(
                PurchaseOrderMapper.toMaps(
                    purchaseOrderRepository.findAll().stream()
                        .filter(
                            po ->
                                visible(po, a)
                                    && (status == null || po.orderStatus == status)
                                    && (q == null
                                        || po.poNumber.toLowerCase().contains(q.toLowerCase())))
                        .sorted(Comparator.comparing((PurchaseOrder po) -> po.createdAt).reversed())
                        .toList()),
                page,
                size));
  }

  public Map<String, Object> order(UUID id) {
    Actor a = auth("BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(tx -> detail(own(id, a, false)));
  }

  public Map<String, Object> items(UUID id) {
    return map("content", order(id).get("items"));
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  public Map<String, Object> detail(PurchaseOrder po) {
    var m = PurchaseOrderMapper.toMap(po);
    m.put("items", PoItemMapper.toMaps(lines(po.id)));
    m.put("production", ProductionTrackingMapper.toMap(tracking(po.id)));
    m.put("responseDeadline", po.createdAt.plusHours(24));
    return m;
  }

  private List<PoItem> lines(UUID id) {
    return poItemRepository.findAllByPurchaseOrderId(id);
  }

  public PurchaseOrder own(UUID id, Actor a, boolean lock) {
    var po =
        lock
            ? purchaseOrderRepository.findLockedById(id).orElseThrow(ApiException::notFound)
            : purchaseOrderRepository.findById(id).orElseThrow(ApiException::notFound);
    if (!visible(po, a)) throw notFound();
    return po;
  }

  private ProductionTracking tracking(UUID id) {
    return productionTrackingRepository.findFirstByPurchaseOrderId(id);
  }

  public void transition(PurchaseOrder po, OrderStatus next, UUID actor, String remarks) {
    var h = new OrderStatusHistory();
    h.purchaseOrderId = po.id;
    h.previousStatus = next == OrderStatus.ORDER_CREATED ? null : po.orderStatus;
    h.newStatus = next;
    h.changedBy = actor;
    h.remarks = remarks;
    orderStatusHistoryRepository.save(h);
    po.orderStatus = next;
    po.updatedAt = now();
  }

  private boolean visible(PurchaseOrder po, Actor a) {
    return a.is("ADMIN")
        || a.is("BUYER") && Objects.equals(a.id(), po.buyerCompanyId)
        || a.is("SUPPLIER") && Objects.equals(a.id(), po.supplierCompanyId);
  }
}
