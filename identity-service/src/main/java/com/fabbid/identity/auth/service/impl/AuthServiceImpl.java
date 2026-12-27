package com.fabbid.identity.auth.service.impl;

import static com.fabbid.identity.common.exception.ApiException.*;
import static com.fabbid.identity.common.util.ApiPayload.map;
import static com.fabbid.identity.common.util.BusinessValues.now;
import static com.fabbid.identity.common.util.RequestValidation.optional;
import static com.fabbid.identity.common.util.RequestValidation.required;
import static com.fabbid.identity.common.util.RequestValidation.str;

import com.fabbid.identity.auth.dto.request.LoginRequest;
import com.fabbid.identity.auth.dto.request.RegisterRequest;
import com.fabbid.identity.auth.dto.response.LoginResponse;
import com.fabbid.identity.auth.dto.response.RegistrationResponse;
import com.fabbid.identity.auth.service.AuthService;
import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.companies.dto.mapper.CompanyMapper;
import com.fabbid.identity.companies.dto.response.CompanySummaryResponse;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.notifications.entity.Notification;
import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import com.fabbid.identity.notifications.repository.NotificationRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
  @PersistenceContext private EntityManager entityManager;

  private final CompanyRepository companyRepository;
  private final PasswordEncoder passwords;
  private final byte[] jwt;
  private final String dummy;

  private final NotificationRepository notificationRepository;

  public AuthServiceImpl(CompanyRepository companyRepository,
      PasswordEncoder passwords,
      @Value("${fabbid-security.jwt-secret}") String jwt,
      NotificationRepository notificationRepository) {
    this.companyRepository = companyRepository;
    this.passwords = passwords;

    this.jwt = jwt.getBytes(StandardCharsets.UTF_8);
    if (this.jwt.length < 32) throw new IllegalStateException("JWT_SECRET requires 32+ bytes");
    this.dummy = passwords.encode(UUID.randomUUID().toString());
    this.notificationRepository = notificationRepository;
  }

  @Transactional
  public RegistrationResponse register(RegisterRequest request) {
    Company c = CompanyMapper.toEntity(request);
    require(request.companyRole() != null, "companyRole is required");
    c.companyRole = request.companyRole();
    require(c.companyRole != CompanyRole.ADMIN, "Public admin registration forbidden");
    c.companyName = required(request.companyName(), "companyName", 200);
    c.email = email(request.email());
    c.passwordHash = passwords.encode(password(request.password()));
    c.gstNumber = required(request.gstNumber(), "gstNumber", 15);
    c.registrationNumber = required(request.registrationNumber(), "registrationNumber", 100);
    registrationProfile(c, request);
    state(companyRepository.findFirstByEmail(c.email) == null, "Email already registered");
    companyRepository.save(c);
    entityManager.flush();
    admins("New company", c.companyName + " registered", c.id);
    return new RegistrationResponse(c.id, c.companyName, c.companyRole, c.status,
        c.verificationStatus, "UPLOAD_DOCUMENTS");
  }

  @Transactional
  public LoginResponse login(LoginRequest request) {
    String e = email(request.email()), p = request.password();
    if (p == null || p.getBytes(StandardCharsets.UTF_8).length > 72)
      throw new ApiException(401, "Invalid credentials");
    Company c = companyRepository.findFirstByEmail(e);
    if (!passwords.matches(p, c == null ? dummy : c.passwordHash)
        || c == null
        || c.status != CompanyStatus.ACTIVE) throw new ApiException(401, "Invalid credentials");
    try {
      var t = now();
      var claims =
          new JWTClaimsSet.Builder()
              .subject(c.id.toString())
              .issuer("fabbid-identity")
              .audience("fabbid-api")
              .issueTime(Date.from(t.toInstant()))
              .expirationTime(Date.from(t.plusMinutes(30).toInstant()))
              .jwtID(UUID.randomUUID().toString())
              .claim("companyId", c.id.toString())
              .claim("role", c.companyRole.name())
              .claim("purpose", "ACCESS")
              .build();
      var signed = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
      signed.sign(new MACSigner(jwt));
      c.lastLoginAt = t;
      return new LoginResponse(signed.serialize(), "Bearer", 1800, CompanyMapper.toSummary(c));
    } catch (JOSEException ex) {
      throw new IllegalStateException(ex);
    }
  }

  @Transactional
  public CompanySummaryResponse me() {
    return CompanyMapper.toSummary(active());
  }

  @Transactional
  public Map<String, Object> logout() {
    active();
    return map("loggedOut", true);
  }

  private Company active() {
    Actor a = Actor.current().role("BUYER", "SUPPLIER", "ADMIN");
    Company c = companyRepository.findById(a.id()).orElseThrow(ApiException::notFound);
    if (c.status != CompanyStatus.ACTIVE || !c.companyRole.name().equals(a.role()))
      throw forbidden();
    return c;
  }

  private void admins(String title, String msg, UUID id) {
    for (Company c :
        companyRepository.findAllByCompanyRoleAndStatus(CompanyRole.ADMIN, CompanyStatus.ACTIVE))
      notice(c.id, title, msg, NotificationReferenceModule.COMPANY, id);
  }

  private String email(String email) {
    String e = required(email, "email", 255).toLowerCase(Locale.ROOT);
    require(e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"), "Invalid email");
    return e;
  }

  private void notice(
      UUID recipient, String title, String message, NotificationReferenceModule module, UUID ref) {
    Notification n = new Notification();
    n.companyId = recipient;
    n.title = title;
    n.message = message;
    n.referenceModule = module;
    n.referenceId = ref;
    notificationRepository.save(n);
  }

  private String password(Map<String, ?> b, String k) {
    return password(str(b, k));
  }

  private String password(String p) {
    require(
        p != null && p.length() >= 12 && p.getBytes(StandardCharsets.UTF_8).length <= 72,
        "Password must be 12-72 UTF-8 bytes");
    return p;
  }

  private void registrationProfile(Company company, RegisterRequest request) {
    company.industry = request.industry();
    require(company.companyRole != CompanyRole.SUPPLIER || company.industry != null,
        "Supplier industry required");
    company.website = optional(request.website(), "website", 500);
    company.contactNumber = optional(request.contactNumber(), "contactNumber", 20);
    company.addressLine1 = optional(request.addressLine1(), "addressLine1", 255);
    company.addressLine2 = optional(request.addressLine2(), "addressLine2", 255);
    company.city = optional(request.city(), "city", 100);
    company.stateName = optional(request.stateName(), "stateName", 100);
    company.postalCode = optional(request.postalCode(), "postalCode", 20);
    if (request.country() != null) company.country = required(request.country(), "country", 100);
    company.updatedAt = now();
  }
}
