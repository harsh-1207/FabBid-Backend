package com.fabbid.identity.companies.service;

import static com.fabbid.identity.common.exception.ApiException.*;

import com.fabbid.identity.companies.dto.request.ChangePasswordRequest;
import com.fabbid.identity.companies.dto.request.UpdateCompanyRequest;
import com.fabbid.identity.companies.dto.request.VerificationSubmitRequest;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.entity.CompanyVerificationHistory;
import com.fabbid.identity.companies.enums.CompanyVerificationAction;
import com.fabbid.identity.companies.enums.VerificationStatus;
import java.util.*;

public interface CompanyService {
  Map<String, Object> company();

  Map<String, Object> update(UpdateCompanyRequest request);

  Map<String, Object> changePassword(ChangePasswordRequest request);

  Map<String, Object> verification();

  Map<String, Object> history();

  Map<String, Object> submit(VerificationSubmitRequest request);

  void verification(
      Company c,
      VerificationStatus next,
      CompanyVerificationAction action,
      UUID actor,
      String remarks);

  List<CompanyVerificationHistory> verificationHistory(UUID id);
}
