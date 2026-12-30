package com.fabbid.identity.documents.controller;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.documents.dto.mapper.DocumentsResponseMapper;
import com.fabbid.identity.documents.dto.request.DocumentReviewRequest;
import com.fabbid.identity.documents.dto.response.CompanyDocumentResponse;
import com.fabbid.identity.documents.service.AdminDocumentService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class AdminDocumentController {
  private final AdminDocumentService service;
  private final DocumentsResponseMapper responseMapper;

  public AdminDocumentController(AdminDocumentService service, DocumentsResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PreAuthorize("hasRole(\'ADMIN\')")
  @GetMapping("/api/v1/identity-administration/companies/{id}/documents")
  public ContentResponse<CompanyDocumentResponse> adminDocs(@PathVariable UUID id) {
    return responseMapper.toCompanyDocumentContent(service.adminDocs(id));
  }

  @PreAuthorize("hasRole(\'ADMIN\')")
  @GetMapping("/api/v1/identity-administration/companies/{id}/documents/{docId}/download")
  public ResponseEntity<Resource> adminDownload(@PathVariable UUID id, @PathVariable UUID docId) {
    return service.adminDownload(id, docId);
  }

  @PreAuthorize("hasRole(\'ADMIN\')")
  @PostMapping("/api/v1/identity-administration/companies/{id}/documents/{docId}/review")
  public CompanyDocumentResponse review(
      @PathVariable UUID id,
      @PathVariable UUID docId,
      @RequestBody @Valid DocumentReviewRequest b) {
    return responseMapper.toCompanyDocument(service.review(id, docId, b));
  }
}
