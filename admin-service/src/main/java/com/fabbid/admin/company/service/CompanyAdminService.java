package com.fabbid.admin.company.service;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.company.dto.request.CompanyDecisionRequest;
import com.fabbid.admin.company.dto.response.CompanyResponse;
import com.fabbid.admin.company.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.admin.company.enums.CompanyRole;
import com.fabbid.admin.company.enums.CompanyStatus;
import com.fabbid.admin.company.enums.VerificationStatus;
import java.util.*;

public interface CompanyAdminService {
  PageResponse<CompanyResponse> companies(
      String q,
      CompanyRole companyRole,
      CompanyStatus status,
      VerificationStatus verificationStatus,
      Industry industry,
      int page,
      int size);

  CompanyResponse company(UUID id);

  ContentResponse<CompanyVerificationHistoryResponse> verificationHistory(UUID id);

  CompanyResponse decision(UUID id, String action, CompanyDecisionRequest request);
}
