package com.fabbid.admin.company.service.impl;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.dto.request.CompanyDecisionRequest;
import com.fabbid.admin.company.dto.response.CompanyResponse;
import com.fabbid.admin.company.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.admin.company.enums.CompanyRole;
import com.fabbid.admin.company.enums.CompanyStatus;
import com.fabbid.admin.company.enums.VerificationStatus;
import com.fabbid.admin.company.feign.CompanyClient;
import com.fabbid.admin.company.service.CompanyAccessService;
import com.fabbid.admin.company.service.CompanyAdminService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CompanyAdminServiceImpl implements CompanyAdminService {
  private final CompanyClient identityClient;
  private final CompanyAccessService companyAccess;

  public CompanyAdminServiceImpl(
      CompanyClient identityClient, CompanyAccessService companyAccess) {
    this.identityClient = identityClient;
    this.companyAccess = companyAccess;
  }

  @Override
  public PageResponse<CompanyResponse> companies(
      String q,
      CompanyRole companyRole,
      CompanyStatus status,
      VerificationStatus verificationStatus,
      Industry industry,
      int page,
      int size) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return identityClient.companyAdminCompanies(
        q, companyRole, status, verificationStatus, industry, page, size);
  }

  @Override
  public CompanyResponse company(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return identityClient.companyAdminCompany(id);
  }

  @Override
  public ContentResponse<CompanyVerificationHistoryResponse> verificationHistory(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return identityClient.companyAdminVerificationHistory(id);
  }

  @Override
  public CompanyResponse decision(UUID id, String action, CompanyDecisionRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return identityClient.companyAdminDecision(id, action, request);
  }
}
