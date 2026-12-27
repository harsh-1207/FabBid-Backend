package com.fabbid.identity.documents.entity;

import com.fabbid.identity.common.persistence.DbRules;
import com.fabbid.identity.common.persistence.NullableUuidConverter;
import com.fabbid.identity.documents.enums.CompanyDocumentType;
import com.fabbid.identity.documents.enums.DocumentStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "company_documents",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_company_documents_0",
          columnNames = {"company_id", "document_type"})
    },
    indexes = {
      @Index(name = "ix_company_documents_1", columnList = "company_id, document_status"),
      @Index(name = "ix_company_documents_2", columnList = "reviewed_by")
    })
@DbRules({
  "CHECK (document_type IN ('GST_CERTIFICATE', 'COMPANY_REGISTRATION', 'ADDRESS_PROOF'))",
  "CHECK (document_status IN ('PENDING', 'ACCEPTED', 'REJECTED'))",
  "CHECK (version >= 0)",
  "CHECK (document_status <> 'REJECTED' OR (review_remarks IS NOT NULL AND"
      + " LENGTH(TRIM(review_remarks)) > 0))",
  "CHECK ((document_status = 'PENDING' AND reviewed_at IS NULL AND reviewed_by IS NULL) OR"
      + " (document_status IN ('ACCEPTED','REJECTED') AND reviewed_at IS NOT NULL AND reviewed_by"
      + " IS NOT NULL))",
  "FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE",
  "FOREIGN KEY (reviewed_by) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class CompanyDocument implements org.springframework.data.domain.Persistable<UUID> {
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

  public CompanyDocument() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "company_id", nullable = false, columnDefinition = "UUID")
  public UUID companyId;

  public UUID getCompanyId() {
    return companyId;
  }

  public void setCompanyId(UUID value) {
    this.companyId = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "document_type", nullable = false, length = 50, columnDefinition = "VARCHAR(50)")
  public CompanyDocumentType documentType;

  public CompanyDocumentType getDocumentType() {
    return documentType;
  }

  public void setDocumentType(CompanyDocumentType value) {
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

  @Enumerated(EnumType.STRING)
  @Column(name = "document_status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public DocumentStatus documentStatus = DocumentStatus.PENDING;

  public DocumentStatus getDocumentStatus() {
    return documentStatus;
  }

  public void setDocumentStatus(DocumentStatus value) {
    this.documentStatus = value;
  }

  @Column(name = "uploaded_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime uploadedAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getUploadedAt() {
    return uploadedAt;
  }

  public void setUploadedAt(OffsetDateTime value) {
    this.uploadedAt = value;
  }

  @Convert(converter = NullableUuidConverter.class)
  @Column(name = "reviewed_by", nullable = true, columnDefinition = "UUID")
  public UUID reviewedBy;

  public UUID getReviewedBy() {
    return reviewedBy;
  }

  public void setReviewedBy(UUID value) {
    this.reviewedBy = value;
  }

  @Column(name = "reviewed_at", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime reviewedAt;

  public OffsetDateTime getReviewedAt() {
    return reviewedAt;
  }

  public void setReviewedAt(OffsetDateTime value) {
    this.reviewedAt = value;
  }

  @Column(
      name = "review_remarks",
      nullable = true,
      length = 1000,
      columnDefinition = "VARCHAR(1000)")
  public String reviewRemarks;

  public String getReviewRemarks() {
    return reviewRemarks;
  }

  public void setReviewRemarks(String value) {
    this.reviewRemarks = value;
  }

  @Version
  @Column(name = "version", nullable = false, columnDefinition = "BIGINT")
  public Long version = 0L;

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long value) {
    this.version = value;
  }
}
