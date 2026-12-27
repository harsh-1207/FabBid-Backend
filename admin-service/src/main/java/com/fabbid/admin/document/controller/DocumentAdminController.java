package com.fabbid.admin.document.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.document.dto.request.DocumentReviewRequest;
import com.fabbid.admin.document.dto.response.CompanyDocumentResponse;
import com.fabbid.admin.document.service.DocumentAdminService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/admin/companies")
public class DocumentAdminController {
  private final DocumentAdminService service;

  public DocumentAdminController(DocumentAdminService service) {
    this.service = service;
  }

  @GetMapping("/{id}/documents")
  public ContentResponse<CompanyDocumentResponse> documents(@PathVariable("id") UUID id) {
    return service.documents(id);
  }

  @GetMapping("/{id}/documents/{docId}/download")
  public ResponseEntity<byte[]> download(
      @PathVariable("id") UUID id, @PathVariable("docId") UUID docId) {
    return service.download(id, docId);
  }

  @PostMapping("/{id}/documents/{docId}/review")
  public CompanyDocumentResponse review(
      @PathVariable("id") UUID id,
      @PathVariable("docId") UUID docId,
      @RequestBody @Valid DocumentReviewRequest request) {
    return service.review(id, docId, request);
  }
}
