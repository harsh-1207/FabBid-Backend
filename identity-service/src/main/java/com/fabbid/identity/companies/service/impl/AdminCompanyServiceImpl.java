package com.fabbid.identity.companies.service.impl;

import static com.fabbid.identity.common.exception.ApiException.*;
import static com.fabbid.identity.common.util.ApiPayload.map;
import static com.fabbid.identity.common.util.ApiPayload.page;
import static com.fabbid.identity.common.util.RequestValidation.optional;
import static com.fabbid.identity.common.util.RequestValidation.reason;
import static com.fabbid.identity.common.util.RequestValidation.version;

import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.companies.dto.mapper.CompaniesRequestMapper;
import com.fabbid.identity.companies.dto.mapper.CompanyMapper;
import com.fabbid.identity.companies.dto.mapper.CompanyVerificationHistoryMapper;
import com.fabbid.identity.companies.dto.request.CompanyDecisionRequest;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.CompanyVerificationAction;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.companies.service.AdminCompanyService;
import com.fabbid.identity.companies.service.CompanyService;
import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fabbid.identity.documents.enums.DocumentStatus;
import com.fabbid.identity.documents.repository.CompanyDocumentRepository;
import com.fabbid.identity.notifications.entity.Notification;
import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import com.fabbid.identity.notifications.repository.NotificationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCompanyServiceImpl implements AdminCompanyService {
  @PersistenceContext private EntityManager entityManager;

  private final CompanyRepository companyRepository;

  private final CompanyDocumentRepository companyDocumentRepository;
  private final NotificationRepository notificationRepository;
  private final CompanyService companyService;

  public AdminCompanyServiceImpl(CompanyRepository companyRepository,
      CompanyDocumentRepository companyDocumentRepository,
      NotificationRepository notificationRepository,
      CompanyService companyService) {
    this.companyRepository = companyRepository;
    this.companyDocumentRepository = companyDocumentRepository;
    this.notificationRepository = notificationRepository;
    this.companyService = companyService;
  }

  @Transactional
  public Map<String, Object> list(
      String q,
      CompanyRole companyRole,
      CompanyStatus status,
      VerificationStatus verificationStatus,
      Industry industry,
      int page,
      int size) {
    admin();
    return page(
        CompanyMapper.toMaps(
            companyRepository.findAll().stream()
                .filter(
                    c ->
                        (q == null
                                || c.companyName.toLowerCase().contains(q.toLowerCase())
                                || c.email.contains(q.toLowerCase()))
                            && (companyRole == null || c.companyRole == companyRole)
                            && (status == null || c.status == status)
                            && (verificationStatus == null
                                || c.verificationStatus == verificationStatus)
                            && (industry == null || c.industry == industry))
                .sorted(Comparator.comparing((Company c) -> c.createdAt).reversed())
                .toList()),
        page,
        size);
  }

  @Transactional
  public Map<String, Object> detail(UUID id) {
    admin();
    return CompanyMapper.toMap(companyRepository.findById(id).orElseThrow(ApiException::notFound));
  }

  @Transactional
  public Map<String, Object> adminHistory(UUID id) {
    admin();
    companyRepository.findById(id).orElseThrow(ApiException::notFound);
    return map("content", CompanyVerificationHistoryMapper.toMaps(companyService.verificationHistory(id)));
  }

  @Transactional
  public Map<String, Object> decision(UUID id, String action, CompanyDecisionRequest request) {
    Map<String, Object> b = CompaniesRequestMapper.toFields(request);
    var a = admin();
    Company c = companyRepository.findLockedById(id).orElseThrow(ApiException::notFound);
    version(b, c.version);
    state(c.companyRole != CompanyRole.ADMIN, "Cannot modify admin account");
    switch (action) {
      case "approve" -> {
        state(c.verificationStatus == VerificationStatus.PENDING, "Company not pending");
        var ds = docs(id);
        state(
            ds.size() == 3
                && ds.stream().allMatch(d -> d.documentStatus == DocumentStatus.ACCEPTED),
            "All three documents must be accepted");
        companyService.verification(
            c,
            VerificationStatus.APPROVED,
            CompanyVerificationAction.APPROVED,
            a.id,
            optional(b, "remarks", 1000));
      }
      case "reject" -> {
        state(
            c.verificationStatus == VerificationStatus.PENDING
                && docs(id).stream()
                    .anyMatch(d -> d.documentStatus == DocumentStatus.REJECTED),
            "Reject at least one document first");
        companyService.verification(
            c, VerificationStatus.REJECTED, CompanyVerificationAction.REJECTED, a.id, reason(b));
      }
      case "activate", "deactivate" -> {
        reason(b);
        c.status = action.equals("activate") ? CompanyStatus.ACTIVE : CompanyStatus.INACTIVE;
      }
    }
    notice(
        c.id,
        "Company " + action,
        Objects.toString(b.getOrDefault("reason", b.getOrDefault("remarks", ""))),
        NotificationReferenceModule.COMPANY,
        c.id);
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

  private Company admin() {
    Company c = active();
    if (c.companyRole != CompanyRole.ADMIN) throw forbidden();
    return c;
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
}
