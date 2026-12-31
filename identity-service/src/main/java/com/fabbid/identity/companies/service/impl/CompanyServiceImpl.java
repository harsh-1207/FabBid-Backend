package com.fabbid.identity.companies.service.impl;

import static com.fabbid.identity.common.exception.ApiException.*;
import static com.fabbid.identity.common.util.ApiPayload.map;
import static com.fabbid.identity.common.util.BusinessValues.now;
import static com.fabbid.identity.common.util.RequestValidation.optional;
import static com.fabbid.identity.common.util.RequestValidation.optionalEnum;
import static com.fabbid.identity.common.util.RequestValidation.required;
import static com.fabbid.identity.common.util.RequestValidation.str;
import static com.fabbid.identity.common.util.RequestValidation.version;

import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.companies.dto.mapper.CompaniesRequestMapper;
import com.fabbid.identity.companies.dto.mapper.CompanyMapper;
import com.fabbid.identity.companies.dto.mapper.CompanyVerificationHistoryMapper;
import com.fabbid.identity.companies.dto.request.ChangePasswordRequest;
import com.fabbid.identity.companies.dto.request.UpdateCompanyRequest;
import com.fabbid.identity.companies.dto.request.VerificationSubmitRequest;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.entity.CompanyVerificationHistory;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.CompanyVerificationAction;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.companies.repository.CompanyVerificationHistoryRepository;
import com.fabbid.identity.companies.service.CompanyService;
import com.fabbid.identity.documents.dto.mapper.CompanyDocumentMapper;
import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fabbid.identity.documents.enums.DocumentStatus;
import com.fabbid.identity.documents.repository.CompanyDocumentRepository;
import com.fabbid.identity.notifications.entity.Notification;
import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import com.fabbid.identity.notifications.repository.NotificationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyServiceImpl implements CompanyService {
  @PersistenceContext private EntityManager entityManager;

  private final CompanyRepository companyRepository;
  private final PasswordEncoder passwords;

  private final CompanyDocumentRepository companyDocumentRepository;
  private final NotificationRepository notificationRepository;
  private final CompanyVerificationHistoryRepository companyVerificationHistoryRepository;

  public CompanyServiceImpl(CompanyRepository companyRepository,
      PasswordEncoder passwords,
      CompanyDocumentRepository companyDocumentRepository,
      NotificationRepository notificationRepository,
      CompanyVerificationHistoryRepository companyVerificationHistoryRepository) {
    this.companyRepository = companyRepository;
    this.passwords = passwords;
    this.companyDocumentRepository = companyDocumentRepository;
    this.notificationRepository = notificationRepository;
    this.companyVerificationHistoryRepository = companyVerificationHistoryRepository;
  }

  @Transactional
  public Map<String, Object> company() {
    return CompanyMapper.toMap(active());
  }

  @Transactional
  public Map<String, Object> update(UpdateCompanyRequest request) {
    Map<String, Object> b = request == null ? null : request.toMap();
    Company c =
        companyRepository.findLockedById(active().id).orElseThrow(ApiException::notFound);
    version(b, c.version);
    profile(
        c,
        b,
        c.verificationStatus == VerificationStatus.NOT_SUBMITTED && docs(c.id).isEmpty());
    if (c.gstNumber != null) state(!companyRepository.existsByGstNumberAndIdNot(c.gstNumber, c.id), "GST number already exists");
    if (c.registrationNumber != null) state(!companyRepository.existsByRegistrationNumberAndIdNot(c.registrationNumber, c.id), "Registration number already exists");
    entityManager.flush();
    return CompanyMapper.toMap(c);
  }

  @Transactional
  public Map<String, Object> changePassword(ChangePasswordRequest request) {
    Map<String, Object> b = CompaniesRequestMapper.toFields(request);
    Company c =
        companyRepository.findLockedById(active().id).orElseThrow(ApiException::notFound);
    version(b, c.version);
    if (!passwords.matches(Objects.toString(b.get("currentPassword"), ""), c.passwordHash))
      throw forbidden();
    c.passwordHash = passwords.encode(password(b, "newPassword"));
    return map("updated", true);
  }

  @Transactional
  public Map<String, Object> verification() {
    Company c = active();
    return map("verificationStatus", c.verificationStatus, "documents", CompanyDocumentMapper.toMaps(docs(c.id)));
  }

  @Transactional
  public Map<String, Object> history() {
    return map("content", CompanyVerificationHistoryMapper.toMaps(verificationHistory(active().id)));
  }

  @Transactional
  public Map<String, Object> submit(VerificationSubmitRequest request) {
    Map<String, Object> b = CompaniesRequestMapper.toFields(request);
    Map<String, Object> body = b == null ? Map.of() : b;
    Company c =
        companyRepository.findLockedById(active().id).orElseThrow(ApiException::notFound);
    version(body, c.version);
    state(
        c.verificationStatus == VerificationStatus.NOT_SUBMITTED
            || c.verificationStatus == VerificationStatus.REJECTED,
        "Cannot submit now");
    var ds = docs(c.id);
    state(
        ds.size() == 3 && ds.stream().noneMatch(d -> d.documentStatus == DocumentStatus.REJECTED),
        "Three current non-rejected documents required");
    verification(
        c,
        VerificationStatus.PENDING,
        c.verificationStatus == VerificationStatus.REJECTED
            ? CompanyVerificationAction.RESUBMITTED
            : CompanyVerificationAction.SUBMITTED,
        c.id,
        optional(body, "remarks", 1000));
    admins("Verification requested", c.companyName, c.id);
    entityManager.flush();
    return CompanyMapper.toMap(c);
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

  private List<CompanyDocument> docs(UUID id) {
    return companyDocumentRepository.findAllByCompanyId(id);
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
        com.fabbid.identity.common.util.RegistrationRules.password(p),
        "Atleast 12 characters, atleast 1 special character, atleast 1 numeric (maximum 72 UTF-8 bytes)");
    return p;
  }

  private void profile(Company c, Map<String, Object> b, boolean legal) {
    if (legal) {
      if (b.containsKey("companyName")) c.companyName = required(b, "companyName", 200);
      if (b.containsKey("gstNumber")) { c.gstNumber = required(b, "gstNumber", 15).toUpperCase(Locale.ROOT); require(com.fabbid.identity.common.util.RegistrationRules.gst(c.gstNumber),"Invalid GSTIN"); }
      if (b.containsKey("registrationNumber"))
        { c.registrationNumber = required(b, "registrationNumber", 100).toUpperCase(Locale.ROOT); require(com.fabbid.identity.common.util.RegistrationRules.registration(c.registrationNumber),"Enter valid CIN or LLPIN"); }
      if (b.containsKey("industry")) c.industry = optionalEnum(b, "industry", Industry.class);
      require(
          c.companyRole != CompanyRole.SUPPLIER || c.industry != null,
          "Supplier industry required");
    } else
      for (String k : List.of("companyName", "gstNumber", "registrationNumber", "industry"))
        if (b.containsKey(k)) throw conflict("Verified legal identity is locked");
    if (b.containsKey("website")) c.website = optional(b, "website", 500);
    if (b.containsKey("contactNumber")) c.contactNumber = optional(b, "contactNumber", 20);
    if (b.containsKey("addressLine1")) c.addressLine1 = optional(b, "addressLine1", 255);
    if (b.containsKey("addressLine2")) c.addressLine2 = optional(b, "addressLine2", 255);
    if (b.containsKey("city")) c.city = optional(b, "city", 100);
    if (b.containsKey("stateName")) c.stateName = optional(b, "stateName", 100);
    if (b.containsKey("postalCode")) c.postalCode = optional(b, "postalCode", 20);
    if (b.containsKey("country")) c.country = required(b, "country", 100);
    c.updatedAt = now();
  }

  public void verification(
      Company c,
      VerificationStatus next,
      CompanyVerificationAction action,
      UUID actor,
      String remarks) {
    var h = new CompanyVerificationHistory();
    h.companyId = c.id;
    h.previousStatus = c.verificationStatus;
    h.newStatus = next;
    h.action = action;
    h.changedBy = actor;
    h.remarks = remarks;
    companyVerificationHistoryRepository.save(h);
    c.verificationStatus = next;
    c.updatedAt = now();
  }

  public List<CompanyVerificationHistory> verificationHistory(UUID id) {
    return companyVerificationHistoryRepository.findAllByCompanyId(id);
  }
}
