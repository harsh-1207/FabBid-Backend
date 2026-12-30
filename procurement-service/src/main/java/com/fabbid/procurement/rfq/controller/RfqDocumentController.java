package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.response.RfqDocumentResponse;
import com.fabbid.procurement.rfq.enums.RfqDocumentType;
import com.fabbid.procurement.rfq.service.RfqDocumentService;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class RfqDocumentController {
  private final RfqDocumentService service;

  private final RfqResponseMapper responseMapper;

  public RfqDocumentController(RfqDocumentService service, RfqResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PostMapping(
      value = "/api/v1/rfqs/{id}/items/{itemId}/documents",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public RfqDocumentResponse upload(
      @PathVariable UUID id,
      @PathVariable UUID itemId,
      @RequestParam RfqDocumentType documentType,
      @RequestParam MultipartFile file) {
    return responseMapper.toRfqDocument(service.upload(id, itemId, documentType, file));
  }

  @GetMapping("/api/v1/rfqs/{id}/items/{itemId}/documents")
  public ContentResponse<RfqDocumentResponse> getDocs(
      @PathVariable UUID id, @PathVariable UUID itemId) {
    return responseMapper.toRfqDocumentContent(service.getDocs(id, itemId));
  }

  @GetMapping("/api/v1/rfqs/{id}/items/{itemId}/documents/{docId}/download")
  public ResponseEntity<Resource> download(
      @PathVariable UUID id, @PathVariable UUID itemId, @PathVariable UUID docId) {
    return service.download(id, itemId, docId);
  }

  @DeleteMapping("/api/v1/rfqs/{id}/items/{itemId}/documents/{docId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteDoc(
      @PathVariable UUID id, @PathVariable UUID itemId, @PathVariable UUID docId) {
    service.deleteDoc(id, itemId, docId);
  }
}
