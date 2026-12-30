package com.fabbid.procurement.common.security;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.ApiPayload.map;
import static com.fabbid.procurement.common.util.RequestValidation.str;

import com.fabbid.procurement.common.feign.IdentityClient;
import com.fabbid.procurement.common.security.Actor;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CompanyAccessPolicy {
  private final IdentityClient identityClient;

  public CompanyAccessPolicy(IdentityClient identityClient) {
    this.identityClient = identityClient;
  }

  public Map<String, Object> supplierProfile(UUID id) {
    return identityClient.supplierProfile(id);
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

  public void notify(UUID id, String title, String message, String module, UUID ref) {
    try {
      identityClient.notifyCompany(
          map(
              "companyId",
              id,
              "title",
              title,
              "message",
              message,
              "referenceModule",
              module,
              "referenceId",
              ref));
    } catch (RuntimeException ex) {
      org.slf4j.LoggerFactory.getLogger(getClass()).warn("Notification failed for {}", id);
    }
  }
}
