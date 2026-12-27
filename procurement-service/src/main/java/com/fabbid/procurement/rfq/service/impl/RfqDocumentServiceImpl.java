package com.fabbid.procurement.rfq.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.ApiPayload.map;

import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.common.security.CompanyAccessPolicy;
import com.fabbid.procurement.rfq.dto.mapper.RfqDocumentMapper;
import com.fabbid.procurement.rfq.entity.RfqDocument;
import com.fabbid.procurement.rfq.enums.RfqDocumentType;
import com.fabbid.procurement.rfq.repository.RfqDocumentRepository;
import com.fabbid.procurement.rfq.service.RfqDocumentService;
import com.fabbid.procurement.rfq.service.RfqService;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RfqDocumentServiceImpl implements RfqDocumentService {
  private final TransactionTemplate transactionTemplate;
  private final RfqDocumentRepository rfqDocumentRepository;
  private final FileStorageService files;
  private final RfqService rfqService;

  private final CompanyAccessPolicy companyAccess;

  public RfqDocumentServiceImpl(TransactionTemplate transactionTemplate,
      RfqDocumentRepository rfqDocumentRepository,
      FileStorageService files,
      RfqService rfqService,
      CompanyAccessPolicy companyAccess) {
    this.transactionTemplate = transactionTemplate;
    this.rfqDocumentRepository = rfqDocumentRepository;
    this.files = files;

    this.rfqService = rfqService;
    this.companyAccess = companyAccess;
  }

  public Map<String, Object> upload(
      UUID id, UUID itemId, RfqDocumentType documentType, MultipartFile file) {
    Actor a = auth("BUYER");
    var up = files.store(file);
    try {
      return transactionTemplate.execute(
          tx -> {
            rfqService.draft(rfqService.own(id, a, true));
            rfqService.item(id, itemId);
            RfqDocument d = new RfqDocument();
            d.rfqItemId = itemId;
            d.documentType = documentType;
            d.storageKey = up.key();
            d.fileMetadata = up.metadata();
            rfqDocumentRepository.save(d);
            return RfqDocumentMapper.toMap(d);
          });
    } catch (RuntimeException e) {
      files.delete(up.key());
      throw e;
    }
  }

  public Map<String, Object> getDocs(UUID id, UUID itemId) {
    rfqService.get(id);
    return transactionTemplate.execute(
        tx -> {
          rfqService.item(id, itemId);
          return map("content", RfqDocumentMapper.toMaps(rfqService.docs(itemId)));
        });
  }

  public ResponseEntity<Resource> download(UUID id, UUID itemId, UUID docId) {
    rfqService.get(id);
    return transactionTemplate.execute(
        tx -> {
          rfqService.item(id, itemId);
          RfqDocument d = doc(itemId, docId);
          return files.download(d.storageKey, d.fileMetadata);
        });
  }

  public void deleteDoc(UUID id, UUID itemId, UUID docId) {
    Actor a = auth("BUYER");
    transactionTemplate.executeWithoutResult(
        tx -> {
          rfqService.draft(rfqService.own(id, a, true));
          rfqService.item(id, itemId);
          var d = doc(itemId, docId);
          String key = d.storageKey;
          rfqDocumentRepository.delete(d);
          FileStorageService.afterCommit(() -> files.delete(key));
        });
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  private RfqDocument doc(UUID item, UUID id) {
    RfqDocument d = rfqDocumentRepository.findById(id).orElseThrow(ApiException::notFound);
    if (!Objects.equals(d.rfqItemId, item)) throw notFound();
    return d;
  }
}
