package com.fabbid.order.fulfillment.dto.mapper;

import com.fabbid.order.fulfillment.dto.response.FeedbackEligibilityResponse;
import com.fabbid.order.fulfillment.dto.response.FeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.ProductionResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierFeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierRatingResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FulfillmentResponseMapper {
  private final ObjectMapper mapper;

  public FulfillmentResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public FeedbackEligibilityResponse toFeedbackEligibility(Map<String, Object> payload) {
    return mapper.convertValue(payload, FeedbackEligibilityResponse.class);
  }

  public FeedbackResponse toFeedback(Map<String, Object> payload) {
    return mapper.convertValue(payload, FeedbackResponse.class);
  }

  public ProductionResponse toProduction(Map<String, Object> payload) {
    return mapper.convertValue(payload, ProductionResponse.class);
  }

  public PurchaseOrderDetailsResponse toPurchaseOrderDetails(Map<String, Object> payload) {
    return mapper.convertValue(payload, PurchaseOrderDetailsResponse.class);
  }

  public SupplierFeedbackResponse toSupplierFeedback(Map<String, Object> payload) {
    return mapper.convertValue(payload, SupplierFeedbackResponse.class);
  }

  public SupplierRatingResponse toSupplierRating(Map<String, Object> payload) {
    return mapper.convertValue(payload, SupplierRatingResponse.class);
  }
}
