package com.fabbid.identity.documents.service;

import static com.fabbid.identity.common.exception.ApiException.*;

import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fabbid.identity.documents.enums.CompanyDocumentType;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {
  Map<String, Object> documents();

  Map<String, Object> upload(CompanyDocumentType documentType, MultipartFile file);

  Map<String, Object> document(UUID id);

  ResponseEntity<Resource> download(UUID id);

  CompanyDocument doc(UUID company, UUID id);
}
