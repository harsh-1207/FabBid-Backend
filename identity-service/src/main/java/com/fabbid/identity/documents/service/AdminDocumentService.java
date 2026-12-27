package com.fabbid.identity.documents.service;

import com.fabbid.identity.documents.dto.request.DocumentReviewRequest;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;

public interface AdminDocumentService {
  Map<String, Object> adminDocs(UUID id);

  ResponseEntity<Resource> adminDownload(UUID id, UUID docId);

  Map<String, Object> review(UUID id, UUID docId, DocumentReviewRequest request);
}
