package com.fabbid.identity.companies.service;

import com.fabbid.identity.companies.dto.request.CompanyDecisionRequest;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import java.util.*;

public interface AdminCompanyService {
  Map<String, Object> list(
      String q,
      CompanyRole companyRole,
      CompanyStatus status,
      VerificationStatus verificationStatus,
      Industry industry,
      int page,
      int size);

  Map<String, Object> detail(UUID id);

  Map<String, Object> adminHistory(UUID id);

  Map<String, Object> decision(UUID id, String action, CompanyDecisionRequest request);
}
