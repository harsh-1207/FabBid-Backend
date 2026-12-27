package com.fabbid.procurement.common.security;

import static com.fabbid.procurement.common.exception.ApiException.*;

import com.fabbid.procurement.common.exception.ApiException;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;

public record Actor(
    String type, UUID id, String role, String service, String bearer, long expiresAt)
    implements java.security.Principal {
  public String getName() {
    return id != null ? id.toString() : service != null ? service : "anonymous";
  }

  public static Actor current() {
    var a = SecurityContextHolder.getContext().getAuthentication();
    if (a == null || !(a.getPrincipal() instanceof Actor actor))
      throw new ApiException(401, "Authentication required");
    return actor;
  }

  public boolean is(String r) {
    return "COMPANY".equals(type) && r.equals(role);
  }

  public Actor role(String... roles) {
    if (!"COMPANY".equals(type) || java.util.Arrays.stream(roles).noneMatch(role::equals))
      throw forbidden();
    return this;
  }

  public void service(String... services) {
    if (!"SERVICE".equals(type) || java.util.Arrays.stream(services).noneMatch(service::equals))
      throw forbidden();
  }

  public void own(UUID owner) {
    if (!java.util.Objects.equals(id, owner)) throw notFound();
  }
}
