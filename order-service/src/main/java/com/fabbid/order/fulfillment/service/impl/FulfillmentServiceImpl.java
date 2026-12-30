package com.fabbid.order.fulfillment.service.impl;

import static com.fabbid.order.common.exception.ApiException.*;
import static com.fabbid.order.common.util.BusinessValues.now;
import static com.fabbid.order.common.util.RequestValidation.optional;
import static com.fabbid.order.common.util.RequestValidation.reason;
import static com.fabbid.order.common.util.RequestValidation.str;
import static com.fabbid.order.common.util.RequestValidation.uuid;
import static com.fabbid.order.common.util.RequestValidation.version;

import com.fabbid.order.common.exception.ApiException;
import com.fabbid.order.common.security.Actor;
import com.fabbid.order.common.security.CompanyAccessPolicy;
import com.fabbid.order.fulfillment.dto.request.OrderActionRequest;
import com.fabbid.order.fulfillment.entity.ProductionTracking;
import com.fabbid.order.fulfillment.enums.ProductionStatus;
import com.fabbid.order.fulfillment.repository.ProductionTrackingRepository;
import com.fabbid.order.fulfillment.service.FulfillmentService;
import com.fabbid.order.purchaseorder.dto.mapper.PurchaseOrderMapper;
import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.repository.PurchaseOrderRepository;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class FulfillmentServiceImpl implements FulfillmentService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final PurchaseOrderRepository purchaseOrderRepository;
  private final ProductionTrackingRepository productionTrackingRepository;
  private final CompanyAccessPolicy companyAccess;

  private final PurchaseOrderService purchaseOrderService;

  public FulfillmentServiceImpl(TransactionTemplate transactionTemplate,
      PurchaseOrderRepository purchaseOrderRepository,
      ProductionTrackingRepository productionTrackingRepository,
      CompanyAccessPolicy companyAccess,
      PurchaseOrderService purchaseOrderService) {
    this.transactionTemplate = transactionTemplate;
    this.purchaseOrderRepository = purchaseOrderRepository;
    this.productionTrackingRepository = productionTrackingRepository;
    this.companyAccess = companyAccess;
    this.purchaseOrderService = purchaseOrderService;
  }

  public Map<String, Object> action(UUID id, String action, OrderActionRequest request) {
    OrderActionRequest body = request == null ? new OrderActionRequest(null, null, null, null) : request;
    Actor a =
        auth(
            action.equals("cancel") || action.equals("confirm-delivery") ? "BUYER" : "SUPPLIER");
    var result =
        transactionTemplate.execute(
            tx -> {
              PurchaseOrder po = purchaseOrderService.own(id, a, true);
              version(body.version(), po.version);
              String remarks = optional(body.remarks(), "remarks", 1000);
              ProductionTracking t = tracking(id);
              switch (action) {
                case "accept" -> {
                  state(
                      po.orderStatus == OrderStatus.ORDER_CREATED && within(po),
                      "Acceptance window closed");
                  po.advanceInvoiceGeneratedAt = now();
                  po.invoiceBuyerName = Objects.toString(companyAccess.eligibility(po.buyerCompanyId).get("companyName"), po.buyerCompanyId.toString());
                  po.invoiceSupplierName = Objects.toString(companyAccess.eligibility(po.supplierCompanyId).get("companyName"), po.supplierCompanyId.toString());
                  purchaseOrderService.transition(po, OrderStatus.ORDER_ACCEPTED, a.id(), remarks);
                  state(t == null, "Production already exists");
                  t = new ProductionTracking();
                  t.purchaseOrderId = id;
                  productionTrackingRepository.save(t);
                }
                case "reject" -> {
                  state(
                      po.orderStatus == OrderStatus.ORDER_CREATED && within(po),
                      "Rejection window closed");
                  purchaseOrderService.transition(po, OrderStatus.ORDER_REJECTED, a.id(), reason(body.reason(), body.remarks()));
                }
                case "cancel" -> {
                  state(
                      Set.of(OrderStatus.ORDER_CREATED, OrderStatus.ORDER_ACCEPTED)
                              .contains(po.orderStatus) && po.advancePaymentSubmittedAt == null,
                      "Cancellation no longer allowed");
                  purchaseOrderService.transition(po, OrderStatus.CANCELLED, a.id(), reason(body.reason(), body.remarks()));
                }
                case "start-production" -> {
                  state(
                      po.orderStatus == OrderStatus.ORDER_ACCEPTED && t != null && "VERIFIED".equals(po.advancePaymentStatus),
                      "Advance payment must be verified");
                  t.productionStatus = ProductionStatus.IN_PRODUCTION;
                  t.expectedCompletionDate = body.expectedCompletionDate();
                  t.remarks = remarks;
                  t.updatedAt = now();
                  purchaseOrderService.transition(po, OrderStatus.MANUFACTURING_STARTED, a.id(), remarks);
                }
                case "ready-for-dispatch" -> {
                  state(po.orderStatus == OrderStatus.MANUFACTURING_STARTED && t != null, "Manufacturing not started");
                  po.finalInvoiceGeneratedAt = now();
                  t.actualCompletionDate = LocalDate.now(ZoneOffset.UTC);
                  t.updatedAt = now();
                  purchaseOrderService.transition(po, OrderStatus.READY_FOR_DISPATCH, a.id(), remarks);
                }
                case "dispatch" -> {
                  state(
                      po.orderStatus == OrderStatus.READY_FOR_DISPATCH && "VERIFIED".equals(po.finalPaymentStatus)
                          && t != null
                          && t.productionStatus == ProductionStatus.IN_PRODUCTION,
                      "Balance payment must be verified");
                  t.productionStatus = ProductionStatus.DISPATCHED;
                  t.actualCompletionDate = LocalDate.now(ZoneOffset.UTC);
                  t.updatedAt = now();
                  t.remarks = remarks;
                  purchaseOrderService.transition(po, OrderStatus.OUT_FOR_DELIVERY, a.id(), remarks);
                }
                case "confirm-delivery" -> {
                  state(po.orderStatus == OrderStatus.OUT_FOR_DELIVERY, "Order not dispatched");
                  purchaseOrderService.transition(po, OrderStatus.DELIVERED, a.id(), remarks);
                }
              }
              entityManager.flush();
              return purchaseOrderService.detail(po);
            });
    companyAccess.notify(
        uuid(result, a.is("BUYER") ? "supplierCompanyId" : "buyerCompanyId"),
        switch(action){case "accept" -> "Advance invoice available";case "ready-for-dispatch" -> "Balance invoice available";default -> "Order " + str(result,"orderStatus");},
        str(result, "poNumber") + (action.equals("accept") ? ": Download your 30% advance invoice and submit payment proof." : action.equals("ready-for-dispatch") ? ": Download your 70% balance invoice and submit payment proof." : ""),
        "ORDER",
        id);
    return result;
  }

  public void expire() {
    var cancelled =
        transactionTemplate.execute(
            tx -> {
              List<Map<String, Object>> out = new ArrayList<>();
              for (var x :
                  purchaseOrderRepository.findAllByOrderStatusAndCreatedAtLessThanEqual(
                      OrderStatus.ORDER_CREATED, now().minusHours(24))) {
                var po =
                    purchaseOrderRepository
                        .findLockedById(x.id)
                        .orElseThrow(ApiException::notFound);
                if (po.orderStatus == OrderStatus.ORDER_CREATED && !within(po)) {
                  purchaseOrderService.transition(
                      po, OrderStatus.CANCELLED, null, "Supplier did not respond within 24 hours");
                  out.add(PurchaseOrderMapper.toMap(po));
                }
              }
              return out;
            });
    for (var po : cancelled) {
      UUID id = uuid(po, "id");
      for (String k : List.of("buyerCompanyId", "supplierCompanyId"))
        companyAccess.notify(
            uuid(po, k), "Purchase order expired", str(po, "poNumber"), "ORDER", id);
    }
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  private ProductionTracking tracking(UUID id) {
    return productionTrackingRepository.findFirstByPurchaseOrderId(id);
  }

  private boolean within(PurchaseOrder po) {
    return now().isBefore(po.createdAt.plusHours(24));
  }
}
