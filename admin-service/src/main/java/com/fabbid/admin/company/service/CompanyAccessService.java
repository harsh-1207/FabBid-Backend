package com.fabbid.admin.company.service;

import static com.fabbid.admin.common.exception.ApiException.*;
import static com.fabbid.admin.common.util.RequestValidation.str;

import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.feign.CompanyClient;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CompanyAccessService {
  private final CompanyClient identityClient;

  public CompanyAccessService(CompanyClient identityClient) {
    this.identityClient = identityClient;
  }

  public Map<String, Object> eligibility(UUID id) {
    return identityClient.eligibility(id);
  }

  public Map<String, Object> active(Actor actor, boolean approved, String... roles) {
    actor.role(roles);
    Map<String, Object> company = eligibility(actor.id());
    if (!"ACTIVE".equals(str(company, "status"))
        || !actor.role().equals(str(company, "companyRole"))
        || approved && !"APPROVED".equals(str(company, "verificationStatus"))) throw forbidden();
    return company;
  }

  public boolean eligible(UUID id) {
    var c = eligibility(id);
    return "ACTIVE".equals(str(c, "status")) && "APPROVED".equals(str(c, "verificationStatus"));
  }
}
