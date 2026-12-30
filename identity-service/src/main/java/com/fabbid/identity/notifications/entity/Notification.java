package com.fabbid.identity.notifications.entity;

import com.fabbid.identity.common.persistence.DbRules;
import com.fabbid.identity.common.persistence.NullableUuidConverter;
import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "notifications",
    indexes = {@Index(name = "ix_notifications_1", columnList = "company_id, is_read, created_at")})
@DbRules({
  "CHECK (reference_module IS NULL OR reference_module IN ('COMPANY', 'DOCUMENT', 'RFQ',"
      + " 'QUOTATION', 'AUCTION', 'ORDER'))",
  "CHECK ((is_read = FALSE AND read_at IS NULL) OR (is_read = TRUE AND read_at IS NOT NULL))",
  "CHECK ((reference_module IS NULL AND reference_id IS NULL) OR (reference_module IS NOT NULL AND"
      + " reference_id IS NOT NULL))",
  "FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE"
})
public class Notification implements org.springframework.data.domain.Persistable<UUID> {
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

  public Notification() {}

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

  @Column(name = "title", nullable = false, length = 255, columnDefinition = "VARCHAR(255)")
  public String title;

  public String getTitle() {
    return title;
  }

  public void setTitle(String value) {
    this.title = value;
  }

  @Column(name = "message", nullable = false, columnDefinition = "TEXT")
  public String message;

  public String getMessage() {
    return message;
  }

  public void setMessage(String value) {
    this.message = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "reference_module", nullable = true, length = 50, columnDefinition = "VARCHAR(50)")
  public NotificationReferenceModule referenceModule;

  public NotificationReferenceModule getReferenceModule() {
    return referenceModule;
  }

  public void setReferenceModule(NotificationReferenceModule value) {
    this.referenceModule = value;
  }

  @Convert(converter = NullableUuidConverter.class)
  @Column(name = "reference_id", nullable = true, columnDefinition = "UUID")
  public UUID referenceId;

  public UUID getReferenceId() {
    return referenceId;
  }

  public void setReferenceId(UUID value) {
    this.referenceId = value;
  }

  @Column(name = "is_read", nullable = false, columnDefinition = "BOOLEAN")
  public Boolean isRead = false;

  public Boolean getIsRead() {
    return isRead;
  }

  public void setIsRead(Boolean value) {
    this.isRead = value;
  }

  @Column(name = "read_at", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime readAt;

  public OffsetDateTime getReadAt() {
    return readAt;
  }

  public void setReadAt(OffsetDateTime value) {
    this.readAt = value;
  }

  @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(OffsetDateTime value) {
    this.createdAt = value;
  }
}
