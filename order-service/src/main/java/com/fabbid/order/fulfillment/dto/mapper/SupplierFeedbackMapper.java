package com.fabbid.order.fulfillment.dto.mapper;

import com.fabbid.order.fulfillment.dto.request.FeedbackRequest;
import com.fabbid.order.fulfillment.dto.response.SupplierFeedbackResponse;
import com.fabbid.order.fulfillment.entity.SupplierFeedback;
import java.util.*;

public final class SupplierFeedbackMapper {
  private SupplierFeedbackMapper() {}

  public static SupplierFeedbackResponse toResponse(SupplierFeedback entity) {
    if (entity == null) return null;
    return new SupplierFeedbackResponse(
        entity.id,
        entity.purchaseOrderId,
        entity.buyerCompanyId,
        entity.supplierCompanyId,
        entity.overallRating,
        entity.productQualityRating,
        entity.deliveryTimelinessRating,
        entity.communicationRating,
        entity.serviceEfficiencyRating,
        entity.comments,
        entity.status,
        entity.submittedAt,
        entity.updatedAt);
  }

  public static SupplierFeedback toEntity(FeedbackRequest request) {
    SupplierFeedback f = new SupplierFeedback();
    f.productQualityRating = request.productQualityRating();
    f.deliveryTimelinessRating = request.deliveryTimelinessRating();
    f.communicationRating = request.communicationRating();
    f.serviceEfficiencyRating = request.serviceEfficiencyRating();
    f.comments = request.comments();
    return f;
  }

  public static Map<String, Object> toMap(SupplierFeedback entity) {
    SupplierFeedbackResponse dto = toResponse(entity);
    if (dto == null) return null;
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", dto.id());
    m.put("purchaseOrderId", dto.purchaseOrderId());
    m.put("buyerCompanyId", dto.buyerCompanyId());
    m.put("supplierCompanyId", dto.supplierCompanyId());
    m.put("overallRating", dto.overallRating());
    m.put("productQualityRating", dto.productQualityRating());
    m.put("deliveryTimelinessRating", dto.deliveryTimelinessRating());
    m.put("communicationRating", dto.communicationRating());
    m.put("serviceEfficiencyRating", dto.serviceEfficiencyRating());
    m.put("comments", dto.comments());
    m.put("status", dto.status());
    m.put("submittedAt", dto.submittedAt());
    m.put("updatedAt", dto.updatedAt());
    return m;
  }

  public static List<Map<String, Object>> toMaps(Collection<SupplierFeedback> rows) {
    return rows.stream().map(SupplierFeedbackMapper::toMap).toList();
  }
}
