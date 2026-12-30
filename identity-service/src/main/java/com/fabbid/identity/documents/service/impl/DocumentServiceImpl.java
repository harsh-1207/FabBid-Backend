package com.fabbid.identity.documents.service.impl;

import static com.fabbid.identity.common.exception.ApiException.*;
import static com.fabbid.identity.common.util.ApiPayload.map;
import static com.fabbid.identity.common.util.BusinessValues.now;

import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.documents.dto.mapper.CompanyDocumentMapper;
import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fabbid.identity.documents.enums.CompanyDocumentType;
import com.fabbid.identity.documents.enums.DocumentStatus;
import com.fabbid.identity.documents.repository.CompanyDocumentRepository;
import com.fabbid.identity.documents.service.DocumentService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentServiceImpl implements DocumentService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final CompanyDocumentRepository companyDocumentRepository;
  private final CompanyRepository companyRepository;
  private final FileStorageService files;
  private final com.fabbid.identity.companies.service.CompanyService companyService;

  public DocumentServiceImpl(TransactionTemplate transactionTemplate,
      CompanyDocumentRepository companyDocumentRepository,
      CompanyRepository companyRepository,
      FileStorageService files, com.fabbid.identity.companies.service.CompanyService companyService) {
    this.companyService = companyService;
    this.transactionTemplate = transactionTemplate;
    this.companyDocumentRepository = companyDocumentRepository;
    this.companyRepository = companyRepository;
    this.files = files;
  }

  public Map<String, Object> documents() {
    return transactionTemplate.execute(
        tx -> map("documents", CompanyDocumentMapper.toMaps(docs(active().id))));
  }

  public Map<String, Object> upload(CompanyDocumentType documentType, MultipartFile file) {
    var up = files.store(file);
    try {
      return transactionTemplate.execute(
          tx -> {
            Company c =
                companyRepository
                    .findLockedById(active().id)
                    .orElseThrow(ApiException::notFound);
            state(
                c.verificationStatus == VerificationStatus.NOT_SUBMITTED
                    || c.verificationStatus == VerificationStatus.REJECTED,
                "Documents locked during/after review");
            CompanyDocument d =
                companyDocumentRepository.findFirstByCompanyIdAndDocumentType(c.id, documentType);
            if (d == null) {
              d = new CompanyDocument();
              d.companyId = c.id;
              d.documentType = documentType;
              companyDocumentRepository.save(d);
            } else {
              state(
                  d.documentStatus == DocumentStatus.REJECTED
                      || d.documentStatus == DocumentStatus.PENDING
                          && c.verificationStatus == VerificationStatus.NOT_SUBMITTED,
                  "Only rejected or initial pending document may be replaced");
              String old = d.storageKey;
              FileStorageService.afterCommit(() -> files.delete(old));
            }
            d.storageKey = up.key();
            d.fileMetadata = up.metadata();
            d.uploadedAt = now();
            d.reviewedAt = null;
            d.reviewedBy = null;
            d.reviewRemarks = null;
            d.documentStatus = DocumentStatus.PENDING;
            entityManager.flush();
            if (c.verificationStatus == VerificationStatus.REJECTED && docs(c.id).size() == 3 && docs(c.id).stream().noneMatch(x -> x.documentStatus == DocumentStatus.REJECTED)) {
              companyService.verification(c, VerificationStatus.PENDING, com.fabbid.identity.companies.enums.CompanyVerificationAction.RESUBMITTED, c.id, null);
            }
            entityManager.flush();
            return CompanyDocumentMapper.toMap(d);
          });
    } catch (RuntimeException e) {
      files.delete(up.key());
      throw e;
    }
  }

  public Map<String, Object> document(UUID id) {
    return transactionTemplate.execute(tx -> CompanyDocumentMapper.toMap(doc(active().id, id)));
  }

  public ResponseEntity<Resource> download(UUID id) {
    return transactionTemplate.execute(
        tx -> {
          var d = doc(active().id, id);
          return files.download(d.storageKey, d.fileMetadata);
        });
  }

  private Company active() {
    Actor a = Actor.current().role("BUYER", "SUPPLIER", "ADMIN");
    Company c = companyRepository.findById(a.id()).orElseThrow(ApiException::notFound);
    if (c.status != CompanyStatus.ACTIVE || !c.companyRole.name().equals(a.role()))
      throw forbidden();
    return c;
  }

  public CompanyDocument doc(UUID company, UUID id) {
    CompanyDocument d = companyDocumentRepository.findById(id).orElseThrow(ApiException::notFound);
    if (!Objects.equals(d.companyId, company)) throw notFound();
    return d;
  }

  private List<CompanyDocument> docs(UUID id) {
    return companyDocumentRepository.findAllByCompanyId(id);
  }
}
