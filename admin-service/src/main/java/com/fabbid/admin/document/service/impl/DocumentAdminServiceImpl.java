package com.fabbid.admin.document.service.impl;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.company.service.CompanyAccessService;
import com.fabbid.admin.document.dto.request.DocumentReviewRequest;
import com.fabbid.admin.document.dto.response.CompanyDocumentResponse;
import com.fabbid.admin.document.feign.DocumentClient;
import com.fabbid.admin.document.service.DocumentAdminService;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;

@Service
public class DocumentAdminServiceImpl implements DocumentAdminService {
  private final DocumentClient identityClient;
  private final CompanyAccessService companyAccess;

  public DocumentAdminServiceImpl(
      DocumentClient identityClient, CompanyAccessService companyAccess) {
    this.identityClient = identityClient;
    this.companyAccess = companyAccess;
  }

  @Override
  public ContentResponse<CompanyDocumentResponse> documents(UUID id) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return identityClient.documentAdminDocuments(id);
  }

  @Override
  public ResponseEntity<byte[]> download(UUID id, UUID docId) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return identityClient.documentAdminDownload(id, docId);
  }

  @Override
  public CompanyDocumentResponse review(UUID id, UUID docId, DocumentReviewRequest request) {
    companyAccess.active(Actor.current(), true, "ADMIN");
    return identityClient.documentAdminReview(id, docId, request);
  }
}
