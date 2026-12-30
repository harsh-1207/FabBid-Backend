package com.fabbid.identity.companies.service.impl;

import static com.fabbid.identity.common.exception.ApiException.*;
import static com.fabbid.identity.common.util.ApiPayload.map;

import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.companies.service.IdentityInternalService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdentityInternalServiceImpl implements IdentityInternalService {
  private final CompanyRepository companyRepository;

  public IdentityInternalServiceImpl(CompanyRepository companyRepository) {
    this.companyRepository = companyRepository;
  }

  @Transactional
  public Map<String, Object> eligibility(UUID id) {
    Actor.current()
        .service(
            "procurement-service",
            "auction-service",
            "order-service",
            "admin-service",
            "api-gateway");
    return summary(companyRepository.findById(id).orElseThrow(ApiException::notFound));
  }

  @Transactional
  public Map<String, Object> supplierProfile(UUID id) {
    Actor.current().service("procurement-service");
    var c = companyRepository.findById(id).orElseThrow(ApiException::notFound);
    if (c.companyRole != CompanyRole.SUPPLIER) throw notFound();
    var result = new LinkedHashMap<>(summary(c));
    result.put("website", c.website);
    result.put("email", c.email);
    result.put("contactNumber", c.contactNumber);
    result.put("city", c.city);
    result.put("stateName", c.stateName);
    result.put("country", c.country);
    return result;
  }

  @Transactional
  public Map<String, Object> matching(Industry industry) {
    Actor.current().service("procurement-service");
    return map(
        "content",
        companyRepository
            .findAllByCompanyRoleAndIndustryAndStatusAndVerificationStatus(
                CompanyRole.SUPPLIER, industry, CompanyStatus.ACTIVE, VerificationStatus.APPROVED)
            .stream()
            .map(this::summary)
            .toList());
  }

  private Map<String, Object> summary(Company c) {
    return map(
        "id",
        c.id,
        "companyName",
        c.companyName,
        "companyRole",
        c.companyRole,
        "industry",
        c.industry,
        "status",
        c.status,
        "verificationStatus",
        c.verificationStatus,
        "emailVerified",
        c.emailVerified);
  }
}
