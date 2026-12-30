package com.fabbid.procurement.rfq.service;

import com.fabbid.procurement.rfq.enums.RfqDocumentType;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;

public interface RfqDocumentService {
  Map<String, Object> upload(
      UUID id, UUID itemId, RfqDocumentType documentType, MultipartFile file);

  Map<String, Object> getDocs(UUID id, UUID itemId);

  ResponseEntity<Resource> download(UUID id, UUID itemId, UUID docId);

  void deleteDoc(UUID id, UUID itemId, UUID docId);
}
