package com.fabbid.order.purchaseorder.service.impl;

import static com.fabbid.order.common.exception.ApiException.*;
import static com.fabbid.order.common.util.ApiPayload.map;
import static com.fabbid.order.common.util.BusinessValues.number;
import static com.fabbid.order.common.util.RequestValidation.date;
import static com.fabbid.order.common.util.RequestValidation.optional;
import static com.fabbid.order.common.util.RequestValidation.str;
import static com.fabbid.order.common.util.RequestValidation.uuid;

import com.fabbid.order.common.exception.ApiException;
import com.fabbid.order.common.security.Actor;
import com.fabbid.order.common.security.CompanyAccessPolicy;
import com.fabbid.order.common.util.RequestValidation;
import com.fabbid.order.purchaseorder.dto.mapper.PurchaseorderRequestMapper;
import com.fabbid.order.purchaseorder.dto.request.CreateOrderRequest;
import com.fabbid.order.purchaseorder.entity.PoItem;
import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.feign.AuctionClient;
import com.fabbid.order.purchaseorder.feign.ProcurementClient;
import com.fabbid.order.purchaseorder.repository.PoItemRepository;
import com.fabbid.order.purchaseorder.repository.PurchaseOrderRepository;
import com.fabbid.order.purchaseorder.service.OrderInternalService;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class OrderInternalServiceImpl implements OrderInternalService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final PurchaseOrderRepository purchaseOrderRepository;
  private final PoItemRepository poItemRepository;
  private final CompanyAccessPolicy companyAccess;
  private final ProcurementClient procurementClient;
  private final AuctionClient auctionClient;

  private final PurchaseOrderService purchaseOrderService;

  public OrderInternalServiceImpl(TransactionTemplate transactionTemplate,
      PurchaseOrderRepository purchaseOrderRepository,
      PoItemRepository poItemRepository,
      CompanyAccessPolicy companyAccess,
      ProcurementClient procurementClient,
      AuctionClient auctionClient,
      PurchaseOrderService purchaseOrderService) {
    this.transactionTemplate = transactionTemplate;
    this.purchaseOrderRepository = purchaseOrderRepository;
    this.poItemRepository = poItemRepository;
    this.companyAccess = companyAccess;
    this.procurementClient = procurementClient;
    this.auctionClient = auctionClient;
    this.purchaseOrderService = purchaseOrderService;
  }

  public Map<String, Object> create(CreateOrderRequest request) {
    Map<String, Object> b = PurchaseorderRequestMapper.toFields(request);
    Actor.current().service("auction-service");
    UUID aid = uuid(b, "auctionId"), buyer = uuid(b, "buyerCompanyId");
    PurchaseOrder existing =
        transactionTemplate.execute(tx -> purchaseOrderRepository.findFirstByAuctionId(aid));
    if (existing != null) {
      state(Objects.equals(existing.buyerCompanyId, buyer), "Award mismatch");
      return transactionTemplate.execute(
          tx ->
              purchaseOrderService.detail(
                  purchaseOrderRepository
                      .findById(existing.id)
                      .orElseThrow(ApiException::notFound)));
    }
    var a = auctionClient.snapshot(aid);
    state("CLOSED".equals(str(a, "auctionStatus")), "Auction not closed");
    UUID rid = uuid(a, "rfqId");
    var r = procurementClient.rfqSnapshot(rid);
    state(
        Objects.equals(uuid(r, "buyerCompanyId"), buyer) && "CLOSED".equals(str(r, "rfqStatus")),
        "RFQ award mismatch");
    var result = nested(a, "result");
    state(Boolean.TRUE.equals(result.get("winnerAvailable")), "No winner");
    UUID supplier = uuid(result, "winnerCompanyId"), qid = uuid(result, "winnerQuotationId");
    state(
        companyAccess.eligible(supplier)
            && companyAccess.eligible(buyer)
            && !supplier.equals(buyer),
        "Award company not eligible");
    BigDecimal total = new BigDecimal(str(result, "finalAmount")),
        original = new BigDecimal(str(result, "originalAmount"));
    var q = nested(result, "quotation");
    state(
        Objects.equals(uuid(q, "id"), qid)
            && Objects.equals(uuid(q, "rfqId"), rid)
            && Objects.equals(uuid(q, "supplierCompanyId"), supplier),
        "Quote relationship mismatch");
    var qs = RequestValidation.items(q, "items");
    var rs = RequestValidation.items(r, "items");
    Map<UUID, BigDecimal> amount = allocate(qs, original, total);
    state(
        amount.size() == rs.size()
            && !rs.isEmpty()
            && amount
                .keySet()
                .equals(
                    rs.stream()
                        .map(i -> uuid(i, "id"))
                        .collect(java.util.stream.Collectors.toSet())),
        "Invalid quote coverage");
    Map<String, Object> response;
    try {
      response =
          transactionTemplate.execute(
              tx -> {
                var prior =
                    purchaseOrderRepository.findFirstByAuctionIdOrRfqIdOrQuotationId(aid, rid, qid);
                if (prior != null) {
                  state(
                      Objects.equals(prior.auctionId, aid)
                          && Objects.equals(prior.quotationId, qid)
                          && Objects.equals(prior.buyerCompanyId, buyer),
                      "Conflicting PO");
                  return purchaseOrderService.detail(prior);
                }
                var po = new PurchaseOrder();
                po.poNumber = number("PO");
                po.auctionId = aid;
                po.rfqId = rid;
                po.quotationId = qid;
                po.buyerCompanyId = buyer;
                po.supplierCompanyId = supplier;
                po.currencyCode = str(r, "currencyCode");
                po.totalValue = total;
                po.deliveryAddress = optional(b, "deliveryAddress", 10000);
                if (po.deliveryAddress == null) po.deliveryAddress = str(r, "deliveryLocation");
                po.expectedDeliveryDate = date(b, "expectedDeliveryDate");
                if (po.expectedDeliveryDate == null && str(r, "expectedDeliveryDate") != null)
                  po.expectedDeliveryDate = LocalDate.parse(str(r, "expectedDeliveryDate"));
                require(
                    po.expectedDeliveryDate == null
                        || !po.expectedDeliveryDate.isBefore(po.orderDate),
                    "Expected delivery before order date");
                purchaseOrderRepository.save(po);
                entityManager.flush();
                for (var ri : rs) {
                  PoItem pi = new PoItem();
                  pi.purchaseOrderId = po.id;
                  pi.rfqItemId = uuid(ri, "id");
                  pi.itemName = str(ri, "itemName");
                  pi.description = str(ri, "description");
                  pi.quantity = new BigDecimal(str(ri, "quantity"));
                  pi.totalPrice = amount.get(pi.rfqItemId);
                  pi.unitPrice = pi.totalPrice.divide(pi.quantity, 6, RoundingMode.HALF_UP);
                  require(pi.unitPrice.precision() <= 18, "Unit price overflow");
                  poItemRepository.save(pi);
                }
                purchaseOrderService.transition(po, OrderStatus.ORDER_CREATED, buyer, null);
                entityManager.flush();
                return purchaseOrderService.detail(po);
              });
    } catch (RuntimeException ex) {
      var prior =
          transactionTemplate.execute(tx -> purchaseOrderRepository.findFirstByAuctionId(aid));
      if (prior == null || !Objects.equals(prior.quotationId, qid)) throw ex;
      return transactionTemplate.execute(
          tx ->
              purchaseOrderService.detail(
                  purchaseOrderRepository.findById(prior.id).orElseThrow(ApiException::notFound)));
    }
    companyAccess.notify(
        supplier,
        "Purchase order received",
        str(response, "poNumber"),
        "ORDER",
        uuid(response, "id"));
    companyAccess.notify(
        buyer, "Purchase order created", str(response, "poNumber"), "ORDER", uuid(response, "id"));
    return response;
  }

  public Map<String, Object> lookup(String key, UUID id) {
    Actor.current().service("auction-service", "procurement-service");
    return transactionTemplate.execute(
        tx -> {
          PurchaseOrder po =
              key.equals("snapshot")
                  ? purchaseOrderRepository.findById(id).orElseThrow(ApiException::notFound)
                  : (key.equals("by-rfq")
                      ? purchaseOrderRepository.findFirstByRfqId(id)
                      : purchaseOrderRepository.findFirstByAuctionId(id));
          if (po == null) throw notFound();
          return purchaseOrderService.detail(po);
        });
  }

  private record Allocation(Map<String, Object> item, BigDecimal floor, BigDecimal remainder) {}

  private static Map<UUID, BigDecimal> allocate(
      List<Map<String, Object>> lines, BigDecimal original, BigDecimal finalAmount) {
    state(
        original.signum() >= 0 && finalAmount.signum() >= 0 && finalAmount.compareTo(original) <= 0,
        "Invalid winning totals");
    List<Allocation> as = new ArrayList<>();
    BigDecimal sum = BigDecimal.ZERO;
    for (var item : lines) {
      BigDecimal line = new BigDecimal(str(item, "lineTotal"));
      BigDecimal numerator = line.multiply(finalAmount);
      BigDecimal floor =
          original.signum() == 0
              ? BigDecimal.ZERO.setScale(2)
              : numerator.divide(original, 2, RoundingMode.DOWN);
      BigDecimal remainder =
          original.signum() == 0 ? BigDecimal.ZERO : numerator.subtract(floor.multiply(original));
      as.add(new Allocation(item, floor, remainder));
      sum = sum.add(floor);
    }
    as.sort(
        Comparator.comparing(Allocation::remainder)
            .reversed()
            .thenComparing(x -> str(x.item, "rfqItemId")));
    int cents = finalAmount.subtract(sum).movePointRight(2).intValueExact();
    state(cents >= 0 && cents <= as.size(), "Allocation mismatch");
    Map<UUID, BigDecimal> result = new HashMap<>();
    for (int i = 0; i < as.size(); i++) {
      var a = as.get(i);
      result.put(
          uuid(a.item, "rfqItemId"),
          a.floor.add(i < cents ? new BigDecimal("0.01") : BigDecimal.ZERO));
    }
    return result;
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> nested(Map<String, Object> b, String k) {
    Object v = b.get(k);
    state(v instanceof Map, "Missing " + k);
    return (Map<String, Object>) v;
  }
}
