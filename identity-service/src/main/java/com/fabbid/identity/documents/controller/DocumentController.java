package com.fabbid.identity.documents.controller;

import com.fabbid.identity.documents.dto.mapper.DocumentsResponseMapper;
import com.fabbid.identity.documents.dto.response.CompanyDocumentResponse;
import com.fabbid.identity.documents.dto.response.DocumentsResponse;
import com.fabbid.identity.documents.enums.CompanyDocumentType;
import com.fabbid.identity.documents.service.DocumentService;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class DocumentController {
  private final DocumentService service;

  private final DocumentsResponseMapper responseMapper;

  public DocumentController(DocumentService service, DocumentsResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/companies/me/documents")
  public DocumentsResponse documents() {
    return responseMapper.toDocuments(service.documents());
  }

  @PostMapping(
      value = "/api/v1/companies/me/documents",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public CompanyDocumentResponse upload(
      @RequestParam CompanyDocumentType documentType, @RequestParam MultipartFile file) {
    return responseMapper.toCompanyDocument(service.upload(documentType, file));
  }

  @GetMapping("/api/v1/companies/me/documents/{id}")
  public CompanyDocumentResponse document(@PathVariable UUID id) {
    return responseMapper.toCompanyDocument(service.document(id));
  }

  @GetMapping("/api/v1/companies/me/documents/{id}/download")
  public ResponseEntity<Resource> download(@PathVariable UUID id) {
    return service.download(id);
  }
}
