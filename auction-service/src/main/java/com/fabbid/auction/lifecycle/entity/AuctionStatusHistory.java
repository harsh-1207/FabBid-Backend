package com.fabbid.auction.lifecycle.entity;

import com.fabbid.auction.common.persistence.DbRules;
import com.fabbid.auction.common.persistence.NullableUuidConverter;
import com.fabbid.auction.lifecycle.enums.AuctionAction;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "auction_status_history",
    indexes = {@Index(name = "ix_auction_status_history_1", columnList = "auction_id, changed_at")})
@DbRules({
  "CHECK (previous_status IS NULL OR previous_status IN ('SCHEDULED', 'LIVE', 'CLOSED',"
      + " 'COMPLETED', 'CANCELLED'))",
  "CHECK (new_status IN ('SCHEDULED', 'LIVE', 'CLOSED', 'COMPLETED', 'CANCELLED'))",
  "CHECK (action IN ('CREATED', 'AUTO_STARTED', 'AUTO_CLOSED', 'CLOSED_SINGLE_PARTICIPANT',"
      + " 'CLOSED_NO_PARTICIPANTS', 'FINALIZED', 'CANCELLED'))",
  "CHECK (previous_status IS NULL OR previous_status <> new_status)",
  "FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE CASCADE",
  "FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class AuctionStatusHistory implements org.springframework.data.domain.Persistable<UUID> {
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

  public AuctionStatusHistory() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "auction_id", nullable = false, columnDefinition = "UUID")
  public UUID auctionId;

  public UUID getAuctionId() {
    return auctionId;
  }

  public void setAuctionId(UUID value) {
    this.auctionId = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "previous_status", nullable = true, length = 20, columnDefinition = "VARCHAR(20)")
  public AuctionStatus previousStatus;

  public AuctionStatus getPreviousStatus() {
    return previousStatus;
  }

  public void setPreviousStatus(AuctionStatus value) {
    this.previousStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "new_status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public AuctionStatus newStatus;

  public AuctionStatus getNewStatus() {
    return newStatus;
  }

  public void setNewStatus(AuctionStatus value) {
    this.newStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "action", nullable = false, length = 50, columnDefinition = "VARCHAR(50)")
  public AuctionAction action;

  public AuctionAction getAction() {
    return action;
  }

  public void setAction(AuctionAction value) {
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
