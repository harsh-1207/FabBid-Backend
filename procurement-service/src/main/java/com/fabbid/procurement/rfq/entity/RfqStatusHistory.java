package com.fabbid.procurement.rfq.entity;

import com.fabbid.procurement.common.persistence.DbRules;
import com.fabbid.procurement.common.persistence.NullableUuidConverter;
import com.fabbid.procurement.rfq.enums.RfqAction;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "rfq_status_history",
    indexes = {@Index(name = "ix_rfq_status_history_1", columnList = "rfq_id, changed_at")})
@DbRules({
  "CHECK (previous_status IS NULL OR previous_status IN ('DRAFT', 'PUBLISHED', 'OPEN', 'CLOSED',"
      + " 'CANCELLED', 'AWARDED'))",
  "CHECK (new_status IN ('DRAFT', 'PUBLISHED', 'OPEN', 'CLOSED', 'CANCELLED', 'AWARDED'))",
  "CHECK (action IN ('CREATED', 'PUBLISHED', 'OPENED', 'AUTO_CLOSED', 'CANCELLED', 'AWARDED'))",
  "CHECK (previous_status IS NULL OR previous_status <> new_status)",
  "FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE CASCADE",
  "FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class RfqStatusHistory implements org.springframework.data.domain.Persistable<UUID> {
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

  public RfqStatusHistory() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "rfq_id", nullable = false, columnDefinition = "UUID")
  public UUID rfqId;

  public UUID getRfqId() {
    return rfqId;
  }

  public void setRfqId(UUID value) {
    this.rfqId = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "previous_status", nullable = true, length = 20, columnDefinition = "VARCHAR(20)")
  public RfqStatus previousStatus;

  public RfqStatus getPreviousStatus() {
    return previousStatus;
  }

  public void setPreviousStatus(RfqStatus value) {
    this.previousStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "new_status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public RfqStatus newStatus;

  public RfqStatus getNewStatus() {
    return newStatus;
  }

  public void setNewStatus(RfqStatus value) {
    this.newStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "action", nullable = false, length = 50, columnDefinition = "VARCHAR(50)")
  public RfqAction action;

  public RfqAction getAction() {
    return action;
  }

  public void setAction(RfqAction value) {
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
