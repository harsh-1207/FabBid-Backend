package com.fabbid.identity.documents.service.impl;

import static com.fabbid.identity.common.exception.ApiException.*;
import static com.fabbid.identity.common.util.ApiPayload.map;
import static com.fabbid.identity.common.util.BusinessValues.now;
import static com.fabbid.identity.common.util.RequestValidation.enumValue;
import static com.fabbid.identity.common.util.RequestValidation.optional;
import static com.fabbid.identity.common.util.RequestValidation.reason;
import static com.fabbid.identity.common.util.RequestValidation.version;

import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.documents.dto.mapper.CompanyDocumentMapper;
import com.fabbid.identity.documents.dto.mapper.DocumentsRequestMapper;
import com.fabbid.identity.documents.dto.request.DocumentReviewRequest;
import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fabbid.identity.documents.enums.DocumentStatus;
import com.fabbid.identity.documents.repository.CompanyDocumentRepository;
import com.fabbid.identity.documents.service.AdminDocumentService;
import com.fabbid.identity.documents.service.DocumentService;
import com.fabbid.identity.notifications.entity.Notification;
import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import com.fabbid.identity.notifications.repository.NotificationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDocumentServiceImpl implements AdminDocumentService {
  @PersistenceContext private EntityManager entityManager;

  private final CompanyRepository companyRepository;
  private final FileStorageService files;

  private final CompanyDocumentRepository companyDocumentRepository;
  private final NotificationRepository notificationRepository;
  private final DocumentService documentService;
  private final com.fabbid.identity.companies.service.CompanyService companyService;

  public AdminDocumentServiceImpl(CompanyRepository companyRepository,
      FileStorageService files,
      CompanyDocumentRepository companyDocumentRepository,
      NotificationRepository notificationRepository,
      DocumentService documentService, com.fabbid.identity.companies.service.CompanyService companyService) {
    this.companyService = companyService;
    this.companyRepository = companyRepository;
    this.files = files;
    this.companyDocumentRepository = companyDocumentRepository;
    this.notificationRepository = notificationRepository;
    this.documentService = documentService;
  }

  @Transactional
  public Map<String, Object> adminDocs(UUID id) {
    admin();
    companyRepository.findById(id).orElseThrow(ApiException::notFound);
    return map("content", CompanyDocumentMapper.toMaps(docs(id)));
  }

  @Transactional
  public ResponseEntity<Resource> adminDownload(UUID id, UUID docId) {
    admin();
    var d = documentService.doc(id, docId);
    return files.download(d.storageKey, d.fileMetadata);
  }

  @Transactional
  public Map<String, Object> review(UUID id, UUID docId, DocumentReviewRequest request) {
    Map<String, Object> b = DocumentsRequestMapper.toFields(request);
    Company actor = admin();
    Company c = companyRepository.findLockedById(id).orElseThrow(ApiException::notFound);
    state(c.verificationStatus == VerificationStatus.PENDING, "Company not pending");
    var d = documentService.doc(id, docId);
    version(b, d.version);
    state(d.documentStatus == DocumentStatus.PENDING, "Document already reviewed");
    var next = enumValue(b, "status", DocumentStatus.class);
    require(next != DocumentStatus.PENDING, "Invalid decision");
    d.documentStatus = next;
    d.reviewedBy = actor.id;
    d.reviewedAt = now();
    d.reviewRemarks = next == DocumentStatus.REJECTED ? reason(b) : null;
    notice(
        c.id,
        "Document " + next,
        d.documentType + ": " + Objects.toString(d.reviewRemarks, ""),
        NotificationReferenceModule.DOCUMENT,
        d.id);
    entityManager.flush();
    var all = docs(id);
    if (all.size() == 3 && all.stream().noneMatch(x -> x.documentStatus == DocumentStatus.PENDING)) {
      boolean accepted = all.stream().allMatch(x -> x.documentStatus == DocumentStatus.ACCEPTED);
      companyService.verification(c, accepted ? VerificationStatus.APPROVED : VerificationStatus.REJECTED,
          accepted ? com.fabbid.identity.companies.enums.CompanyVerificationAction.APPROVED : com.fabbid.identity.companies.enums.CompanyVerificationAction.REJECTED,
          actor.id, accepted ? null : "One or more documents require correction");
      notice(c.id, accepted ? "Company verified" : "Documents require correction", "Review your company profile", NotificationReferenceModule.COMPANY, c.id);
    }
    entityManager.flush();
    return CompanyDocumentMapper.toMap(d);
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
