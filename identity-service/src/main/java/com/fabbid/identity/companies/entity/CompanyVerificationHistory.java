package com.fabbid.identity.companies.entity;

import com.fabbid.identity.common.persistence.DbRules;
import com.fabbid.identity.common.persistence.NullableUuidConverter;
import com.fabbid.identity.companies.enums.CompanyVerificationAction;
import com.fabbid.identity.companies.enums.VerificationStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "company_verification_history",
    indexes = {
      @Index(name = "ix_company_verification_history_1", columnList = "company_id, changed_at")
    })
@DbRules({
  "CHECK (previous_status IS NULL OR previous_status IN ('NOT_SUBMITTED', 'PENDING', 'APPROVED',"
      + " 'REJECTED'))",
  "CHECK (new_status IN ('NOT_SUBMITTED', 'PENDING', 'APPROVED', 'REJECTED'))",
  "CHECK (action IN ('SUBMITTED', 'RESUBMITTED', 'APPROVED', 'REJECTED'))",
  "CHECK (previous_status IS NULL OR previous_status <> new_status)",
  "FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE",
  "FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class CompanyVerificationHistory
    implements org.springframework.data.domain.Persistable<UUID> {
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

  public CompanyVerificationHistory() {}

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
  @Column(name = "previous_status", nullable = true, length = 20, columnDefinition = "VARCHAR(20)")
  public VerificationStatus previousStatus;

  public VerificationStatus getPreviousStatus() {
    return previousStatus;
  }

  public void setPreviousStatus(VerificationStatus value) {
    this.previousStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "new_status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public VerificationStatus newStatus;

  public VerificationStatus getNewStatus() {
    return newStatus;
  }

  public void setNewStatus(VerificationStatus value) {
    this.newStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "action", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public CompanyVerificationAction action;

  public CompanyVerificationAction getAction() {
    return action;
  }

  public void setAction(CompanyVerificationAction value) {
    this.action = value;
  }

  @Column(name = "remarks", nullable = true, length = 1000, columnDefinition = "VARCHAR(1000)")
  public String remarks;

  public String getRemarks() {
    return remarks;
  }

  public void setRemarks(String value) {
    this.remarks = value;
  }

  @Convert(converter = NullableUuidConverter.class)
  @Column(name = "changed_by", nullable = true, columnDefinition = "UUID")
  public UUID changedBy;

  public UUID getChangedBy() {
    return changedBy;
  }

  public void setChangedBy(UUID value) {
    this.changedBy = value;
  }

  @Column(name = "changed_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime changedAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getChangedAt() {
    return changedAt;
  }

  public void setChangedAt(OffsetDateTime value) {
    this.changedAt = value;
  }
}
