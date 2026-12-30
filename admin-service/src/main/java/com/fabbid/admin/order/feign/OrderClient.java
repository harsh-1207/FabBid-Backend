package com.fabbid.admin.order.feign;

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
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "order-service", contextId = "adminOrderClient", url = "${fabbid.gateway}")
public interface OrderClient {
  @GetMapping("/api/v1/order-administration/orders")
  PageResponse<PurchaseOrderResponse> orderAdminList(
      @RequestParam(value = "status", required = false) OrderStatus status,
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size);

  @GetMapping("/api/v1/order-administration/orders/{id}")
  PurchaseOrderDetailsResponse orderAdminDetail(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/order-administration/orders/{id}/items")
  ContentResponse<PoItemResponse> orderAdminItems(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/order-administration/orders/{id}/history")
  ContentResponse<OrderStatusHistoryResponse> orderAdminHistory(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/order-administration/orders/{id}/production")
  ProductionResponse orderAdminProduction(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/order-administration/orders/{id}/feedback")
  FeedbackResponse orderAdminFeedback(@PathVariable("id") UUID id);

  @PostMapping("/api/v1/order-administration/orders/{id}/feedback/moderate")
  SupplierFeedbackResponse orderAdminModerate(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ModerateFeedbackRequest request);
}
