package com.fabbid.admin.document.feign;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.document.dto.request.DocumentReviewRequest;
import com.fabbid.admin.document.dto.response.CompanyDocumentResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "identity-service",
    contextId = "adminDocumentClient",
    url = "${fabbid.gateway}")
public interface DocumentClient {
  @GetMapping("/api/v1/identity-administration/companies/{id}/documents")
  ContentResponse<CompanyDocumentResponse> documentAdminDocuments(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/identity-administration/companies/{id}/documents/{docId}/download")
  ResponseEntity<byte[]> documentAdminDownload(
      @PathVariable("id") UUID id, @PathVariable("docId") UUID docId);

  @PostMapping("/api/v1/identity-administration/companies/{id}/documents/{docId}/review")
  CompanyDocumentResponse documentAdminReview(
      @PathVariable("id") UUID id,
      @PathVariable("docId") UUID docId,
      @RequestBody @Valid DocumentReviewRequest request);
}
