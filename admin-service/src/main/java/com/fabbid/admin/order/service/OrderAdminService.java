package com.fabbid.admin.order.service;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.order.dto.request.ModerateFeedbackRequest;
import com.fabbid.admin.order.dto.response.FeedbackResponse;
import com.fabbid.admin.order.dto.response.OrderStatusHistoryResponse;
import com.fabbid.admin.order.dto.response.PoItemResponse;
import com.fabbid.admin.order.dto.response.ProductionResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderResponse;
import com.fabbid.admin.order.dto.response.SupplierFeedbackResponse;
import com.fabbid.admin.order.enums.OrderStatus;
import java.util.*;

public interface OrderAdminService {
  PageResponse<PurchaseOrderResponse> list(OrderStatus status, String q, int page, int size);

  PurchaseOrderDetailsResponse detail(UUID id);

  ContentResponse<PoItemResponse> items(UUID id);

  ContentResponse<OrderStatusHistoryResponse> history(UUID id);

  ProductionResponse production(UUID id);

  FeedbackResponse feedback(UUID id);

  SupplierFeedbackResponse moderate(UUID id, ModerateFeedbackRequest request);
}
