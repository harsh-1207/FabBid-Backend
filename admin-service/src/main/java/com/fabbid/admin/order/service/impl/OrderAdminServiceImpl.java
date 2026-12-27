package com.fabbid.admin.order.service.impl;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.service.CompanyAccessService;
import com.fabbid.admin.order.dto.request.ModerateFeedbackRequest;
import com.fabbid.admin.order.dto.response.FeedbackResponse;
import com.fabbid.admin.order.dto.response.OrderStatusHistoryResponse;
import com.fabbid.admin.order.dto.response.PoItemResponse;
import com.fabbid.admin.order.dto.response.ProductionResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderDetailsResponse;
import com.fabbid.admin.order.dto.response.PurchaseOrderResponse;
import com.fabbid.admin.order.dto.response.SupplierFeedbackResponse;
import com.fabbid.admin.order.enums.OrderStatus;
import com.fabbid.admin.order.feign.OrderClient;
import com.fabbid.admin.order.service.OrderAdminService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class OrderAdminServiceImpl implements OrderAdminService {
  private final OrderClient orderClient;
  private final CompanyAccessService companyAccess;

  public OrderAdminServiceImpl(OrderClient orderClient, CompanyAccessService companyAccess) {
    this.orderClient = orderClient;
    this.companyAccess = companyAccess;
  }

  @Override
  public PageResponse<PurchaseOrderResponse> list(OrderStatus status, String q, int page, int size) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return orderClient.orderAdminList(status, q, page, size);
  }

  @Override
  public PurchaseOrderDetailsResponse detail(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return orderClient.orderAdminDetail(id);
  }

  @Override
  public ContentResponse<PoItemResponse> items(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return orderClient.orderAdminItems(id);
  }

  @Override
  public ContentResponse<OrderStatusHistoryResponse> history(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return orderClient.orderAdminHistory(id);
  }

  @Override
  public ProductionResponse production(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return orderClient.orderAdminProduction(id);
  }

  @Override
  public FeedbackResponse feedback(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return orderClient.orderAdminFeedback(id);
  }

  @Override
  public SupplierFeedbackResponse moderate(UUID id, ModerateFeedbackRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return orderClient.orderAdminModerate(id, request);
  }
}
