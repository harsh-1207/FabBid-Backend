package com.fabbid.order.purchaseorder.dto.mapper;

import com.fabbid.order.fulfillment.dto.response.FeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.ProductionResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierFeedbackResponse;
import com.fabbid.order.purchaseorder.dto.response.ContentResponse;
import com.fabbid.order.purchaseorder.dto.response.OrderStatusHistoryResponse;
import com.fabbid.order.purchaseorder.dto.response.PageResponse;
import com.fabbid.order.purchaseorder.dto.response.PoItemResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.order.purchaseorder.dto.response.PurchaseOrderResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PurchaseorderResponseMapper {
  private final ObjectMapper mapper;

  public PurchaseorderResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public ContentResponse<OrderStatusHistoryResponse> toOrderStatusHistoryContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, OrderStatusHistoryResponse.class));
  }

  public ContentResponse<PoItemResponse> toPoItemContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, PoItemResponse.class));
  }

  public PageResponse<PurchaseOrderResponse> toPurchaseOrderPage(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(PageResponse.class, PurchaseOrderResponse.class));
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
}
