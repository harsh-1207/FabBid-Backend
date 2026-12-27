package com.fabbid.admin.quotation.service.impl;

import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.service.CompanyAccessService;
import com.fabbid.admin.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.admin.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.admin.quotation.enums.QuotationStatus;
import com.fabbid.admin.quotation.feign.QuotationClient;
import com.fabbid.admin.quotation.service.QuotationAdminService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class QuotationAdminServiceImpl implements QuotationAdminService {
  private final QuotationClient procurementClient;
  private final CompanyAccessService companyAccess;

  public QuotationAdminServiceImpl(
      QuotationClient procurementClient, CompanyAccessService companyAccess) {
    this.procurementClient = procurementClient;
    this.companyAccess = companyAccess;
  }

  @Override
  public PageResponse<QuotationDetailsResponse> list(UUID rfqId, QuotationStatus status, int page, int size) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.quotationAdminList(rfqId, status, page, size);
  }

  @Override
  public QuotationDetailsResponse detail(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.quotationAdminDetail(id);
  }

  @Override
  public QuotationDetailsResponse changeStatus(UUID id, ChangeQuotationStatusRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.quotationAdminChangeStatus(id, request);
  }
}
