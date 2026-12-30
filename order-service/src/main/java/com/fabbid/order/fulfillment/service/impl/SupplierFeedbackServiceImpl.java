package com.fabbid.order.fulfillment.service.impl;

import static com.fabbid.order.common.exception.ApiException.*;
import static com.fabbid.order.common.util.ApiPayload.map;
import static com.fabbid.order.common.util.BusinessValues.now;
import static com.fabbid.order.common.util.RequestValidation.optional;
import static com.fabbid.order.common.util.RequestValidation.reason;

import com.fabbid.order.common.exception.ApiException;
import com.fabbid.order.common.security.Actor;
import com.fabbid.order.common.security.CompanyAccessPolicy;
import com.fabbid.order.fulfillment.dto.mapper.SupplierFeedbackMapper;
import com.fabbid.order.fulfillment.dto.request.FeedbackRequest;
import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import com.fabbid.order.fulfillment.entity.SupplierFeedback;
import com.fabbid.order.fulfillment.enums.FeedbackStatus;
import com.fabbid.order.fulfillment.repository.SupplierFeedbackRepository;
import com.fabbid.order.fulfillment.service.SupplierFeedbackService;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.repository.PurchaseOrderRepository;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import java.math.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class SupplierFeedbackServiceImpl implements SupplierFeedbackService {
  private final TransactionTemplate transactionTemplate;
  private final PurchaseOrderRepository purchaseOrderRepository;
  private final SupplierFeedbackRepository supplierFeedbackRepository;

  private final CompanyAccessPolicy companyAccess;
  private final PurchaseOrderService purchaseOrderService;

  public SupplierFeedbackServiceImpl(TransactionTemplate transactionTemplate,
      PurchaseOrderRepository purchaseOrderRepository,
      SupplierFeedbackRepository supplierFeedbackRepository,
      CompanyAccessPolicy companyAccess,
      PurchaseOrderService purchaseOrderService) {
    this.transactionTemplate = transactionTemplate;
    this.purchaseOrderRepository = purchaseOrderRepository;
    this.supplierFeedbackRepository = supplierFeedbackRepository;
    this.companyAccess = companyAccess;
    this.purchaseOrderService = purchaseOrderService;
  }

  public Map<String, Object> feedbackEligibility(UUID id) {
    Actor a = auth("BUYER");
    return transactionTemplate.execute(
        tx -> {
          var po = purchaseOrderService.own(id, a, false);
          return map(
              "eligible",
              po.orderStatus == OrderStatus.DELIVERED,
              "existing",
              SupplierFeedbackMapper.toMap(feedback(id)));
        });
  }

  public Map<String, Object> getFeedback(UUID id) {
    Actor a = auth("BUYER", "ADMIN");
    return transactionTemplate.execute(
        tx -> {
          purchaseOrderService.own(id, a, false);
          return map("feedback", SupplierFeedbackMapper.toMap(feedback(id)));
        });
  }

  public Map<String, Object> rate(UUID id, FeedbackRequest request) {
    Actor a = auth("BUYER");
    var out =
        transactionTemplate.execute(
            tx -> {
              var po = purchaseOrderService.own(id, a, true);
              state(po.orderStatus == OrderStatus.DELIVERED, "Delivery required");
              var f = feedback(id);
              if (f == null) {
                f = SupplierFeedbackMapper.toEntity(request);
                f.purchaseOrderId = id;
                f.buyerCompanyId = po.buyerCompanyId;
                f.supplierCompanyId = po.supplierCompanyId;
                supplierFeedbackRepository.save(f);
              }
              f.productQualityRating = validatedRating(request.productQualityRating(), "productQualityRating");
              f.deliveryTimelinessRating = validatedRating(request.deliveryTimelinessRating(), "deliveryTimelinessRating");
              f.communicationRating = validatedRating(request.communicationRating(), "communicationRating");
              f.serviceEfficiencyRating = validatedRating(request.serviceEfficiencyRating(), "serviceEfficiencyRating");
              f.overallRating =
                  BigDecimal.valueOf(
                          f.productQualityRating
                              + f.deliveryTimelinessRating
                              + f.communicationRating
                              + f.serviceEfficiencyRating)
                      .divide(BigDecimal.valueOf(4), 2, RoundingMode.UNNECESSARY);
              f.comments = optional(request.comments(), "comments", 2000);
              f.updatedAt = now();
              return SupplierFeedbackMapper.toMap(f);
            });
    return out;
  }

  public Map<String, Object> supplierRating(UUID id) {
    Actor a = auth("BUYER");
    return transactionTemplate.execute(
        tx -> rating(purchaseOrderService.own(id, a, false).supplierCompanyId));
  }

  public Map<String, Object> moderate(UUID id, ModerateFeedbackRequest request) {
    auth("ADMIN");
    return transactionTemplate.execute(
        tx -> {
          purchaseOrderRepository.findLockedById(id).orElseThrow(ApiException::notFound);
          var f = feedback(id);
          if (f == null) throw notFound();
          reason(request.reason(), request.remarks());
          require(request.status() != null, "status is required");
          f.status = request.status();
          f.updatedAt = now();
          return SupplierFeedbackMapper.toMap(f);
        });
  }

  private int validatedRating(Integer rating, String field) {
    require(rating != null && rating >= 1 && rating <= 5, "Invalid " + field);
    return rating;
  }

  public Map<String, Object> internalRating(UUID id) {
    Actor.current().service("procurement-service");
    return transactionTemplate.execute(tx -> rating(id));
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  private SupplierFeedback feedback(UUID id) {
    return supplierFeedbackRepository.findFirstByPurchaseOrderId(id);
  }

  private Map<String, Object> rating(UUID supplier) {
    var fs =
        supplierFeedbackRepository.findAllBySupplierCompanyIdAndStatus(
            supplier, FeedbackStatus.ACTIVE);
    if (fs.isEmpty()) return map("count", 0, "averageOverall", null);
    BigDecimal count = BigDecimal.valueOf(fs.size());
    return map(
        "count",
        fs.size(),
        "averageOverall",
        fs.stream()
            .map(f -> f.overallRating)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(count, 2, RoundingMode.HALF_UP),
        "averageProductQuality",
        BigDecimal.valueOf(fs.stream().mapToInt(f -> f.productQualityRating).sum())
            .divide(count, 2, RoundingMode.HALF_UP),
        "averageDeliveryTimeliness",
        BigDecimal.valueOf(fs.stream().mapToInt(f -> f.deliveryTimelinessRating).sum())
            .divide(count, 2, RoundingMode.HALF_UP),
        "averageCommunication",
        BigDecimal.valueOf(fs.stream().mapToInt(f -> f.communicationRating).sum())
            .divide(count, 2, RoundingMode.HALF_UP),
        "averageServiceEfficiency",
        BigDecimal.valueOf(fs.stream().mapToInt(f -> f.serviceEfficiencyRating).sum())
            .divide(count, 2, RoundingMode.HALF_UP));
  }
}
