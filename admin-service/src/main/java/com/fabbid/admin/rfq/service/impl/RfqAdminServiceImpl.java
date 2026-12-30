package com.fabbid.admin.rfq.service.impl;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.service.CompanyAccessService;
import com.fabbid.admin.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.admin.rfq.dto.request.RfqRequest;
import com.fabbid.admin.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqResponse;
import com.fabbid.admin.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.admin.rfq.enums.RfqStatus;
import com.fabbid.admin.rfq.feign.RfqClient;
import com.fabbid.admin.rfq.service.RfqAdminService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class RfqAdminServiceImpl implements RfqAdminService {
  private final RfqClient procurementClient;
  private final CompanyAccessService companyAccess;

  public RfqAdminServiceImpl(
      RfqClient procurementClient, CompanyAccessService companyAccess) {
    this.procurementClient = procurementClient;
    this.companyAccess = companyAccess;
  }

  @Override
  public PageResponse<RfqResponse> list(
      RfqStatus status, Industry industry, String q, int page, int size) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.rfqAdminList(status, industry, q, page, size);
  }

  @Override
  public RfqDetailsResponse detail(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.rfqAdminDetail(id);
  }

  @Override
  public ContentResponse<RfqItemDetailsResponse> items(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.rfqAdminItems(id);
  }

  @Override
  public ContentResponse<RfqStatusHistoryResponse> history(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.rfqAdminHistory(id);
  }

  @Override
  public RfqDetailsResponse update(UUID id, RfqRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.rfqAdminUpdate(id, request);
  }

  @Override
  public RfqDetailsResponse changeStatus(UUID id, ChangeRfqStatusRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return procurementClient.rfqAdminChangeStatus(id, request);
  }
}
