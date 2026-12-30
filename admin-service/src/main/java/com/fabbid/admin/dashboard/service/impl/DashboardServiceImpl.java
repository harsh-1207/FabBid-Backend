package com.fabbid.admin.dashboard.service.impl;

import com.fabbid.admin.auction.enums.AuctionStatus;
import com.fabbid.admin.auction.feign.AuctionClient;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.enums.CompanyRole;
import com.fabbid.admin.company.enums.VerificationStatus;
import com.fabbid.admin.company.feign.CompanyClient;
import com.fabbid.admin.company.service.CompanyAccessService;
import com.fabbid.admin.dashboard.dto.response.DashboardResponse;
import com.fabbid.admin.dashboard.service.DashboardService;
import com.fabbid.admin.order.enums.OrderStatus;
import com.fabbid.admin.order.feign.OrderClient;
import com.fabbid.admin.quotation.enums.QuotationStatus;
import com.fabbid.admin.quotation.feign.QuotationClient;
import com.fabbid.admin.rfq.enums.RfqStatus;
import com.fabbid.admin.rfq.feign.RfqClient;
import java.util.*;
import java.util.function.Function;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {
  private final CompanyClient identity;
  private final RfqClient rfq;
  private final QuotationClient quotation;
  private final AuctionClient auction;
  private final OrderClient order;
  private final CompanyAccessService access;

  public DashboardServiceImpl(
      CompanyClient identity,
      RfqClient rfq,
      QuotationClient quotation,
      AuctionClient auction,
      OrderClient order,
      CompanyAccessService access) {
    this.identity = identity;
    this.rfq = rfq;
    this.quotation = quotation;
    this.auction = auction;
    this.order = order;
    this.access = access;
  }

  private <E extends Enum<E>> Map<String, Long> counts(
      E[] values, Function<E, com.fabbid.admin.common.dto.response.PageResponse<?>> loader) {
    Map<String, Long> result = new LinkedHashMap<>();
    for (E value : values)
      result.put(value.name(), (long) loader.apply(value).totalElements());
    return result;
  }

  @Override
  public DashboardResponse dashboard() {
    access.active(Actor.current(), true, "ADMIN");
    return new DashboardResponse(
        counts(
            CompanyRole.values(),
            role -> identity.companyAdminCompanies(null, role, null, null, null, 0, 1)),
        counts(
            VerificationStatus.values(),
            s -> identity.companyAdminCompanies(null, null, null, s, null, 0, 1)),
        counts(RfqStatus.values(), s -> rfq.rfqAdminList(s, null, null, 0, 1)),
        counts(QuotationStatus.values(), s -> quotation.quotationAdminList(null, s, 0, 1)),
        counts(AuctionStatus.values(), s -> auction.auctionAdminList(null, s, 0, 1)),
        counts(OrderStatus.values(), s -> order.orderAdminList(s, null, 0, 1)));
  }
}
