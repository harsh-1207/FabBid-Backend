package com.fabbid.admin.document.service;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.document.dto.request.DocumentReviewRequest;
import com.fabbid.admin.document.dto.response.CompanyDocumentResponse;
import java.util.*;
import org.springframework.http.*;

public interface DocumentAdminService {
  ContentResponse<CompanyDocumentResponse> documents(UUID id);

  ResponseEntity<byte[]> download(UUID id, UUID docId);

  CompanyDocumentResponse review(UUID id, UUID docId, DocumentReviewRequest request);
}
