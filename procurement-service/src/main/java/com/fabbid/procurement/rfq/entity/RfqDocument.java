package com.fabbid.procurement.rfq.entity;

import com.fabbid.procurement.common.persistence.DbRules;
import com.fabbid.procurement.rfq.enums.RfqDocumentType;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "rfq_documents",
    indexes = {@Index(name = "ix_rfq_documents_1", columnList = "rfq_item_id")})
@DbRules({
  "CHECK (document_type IN ('TECHNICAL_DRAWING', 'SPECIFICATION_FILE', 'TERMS_AND_CONDITIONS',"
      + " 'OTHER'))",
  "FOREIGN KEY (rfq_item_id) REFERENCES rfq_items (id) ON DELETE CASCADE"
})
public class RfqDocument implements org.springframework.data.domain.Persistable<UUID> {
  @Transient private boolean newEntity = true;

  @Override
  public boolean isNew() {
    return newEntity;
  }

  @PostPersist
  @PostLoad
  public void markNotNew() {
    newEntity = false;
  }

  public RfqDocument() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "rfq_item_id", nullable = false, columnDefinition = "UUID")
  public UUID rfqItemId;

  public UUID getRfqItemId() {
    return rfqItemId;
  }

  public void setRfqItemId(UUID value) {
    this.rfqItemId = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "document_type", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public RfqDocumentType documentType;

  public RfqDocumentType getDocumentType() {
    return documentType;
  }

  public void setDocumentType(RfqDocumentType value) {
    this.documentType = value;
  }

  @Column(name = "file_metadata", nullable = true, columnDefinition = "TEXT")
  public String fileMetadata;

  public String getFileMetadata() {
    return fileMetadata;
  }

  public void setFileMetadata(String value) {
    this.fileMetadata = value;
  }

  @Column(name = "storage_key", nullable = false, length = 1000, columnDefinition = "VARCHAR(1000)")
  @com.fasterxml.jackson.annotation.JsonIgnore
  public String storageKey;

  @com.fasterxml.jackson.annotation.JsonIgnore
  public String getStorageKey() {
    return storageKey;
  }

  public void setStorageKey(String value) {
    this.storageKey = value;
  }

  @Column(name = "uploaded_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime uploadedAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getUploadedAt() {
    return uploadedAt;
  }

  public void setUploadedAt(OffsetDateTime value) {
    this.uploadedAt = value;
  }
}
