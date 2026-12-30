package com.fabbid.auction.bidding.entity;

import com.fabbid.auction.common.persistence.DbRules;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "auction_bids",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_auction_bids_0",
          columnNames = {"auction_id", "idempotency_key"})
    },
    indexes = {
      @Index(name = "ix_auction_bids_1", columnList = "auction_id, is_valid, amount, submitted_at"),
      @Index(
          name = "ix_auction_bids_2",
          columnList = "auction_id, supplier_company_id, submitted_at")
    })
@DbRules({
  "CHECK (amount > 0)",
  "CHECK ((is_valid = TRUE AND rejection_reason IS NULL) OR (is_valid = FALSE AND rejection_reason"
      + " IS NOT NULL AND LENGTH(TRIM(rejection_reason)) > 0))",
  "FOREIGN KEY (auction_id, supplier_company_id) REFERENCES auction_participants (auction_id,"
      + " supplier_company_id) ON DELETE RESTRICT"
})
public class AuctionBid implements org.springframework.data.domain.Persistable<UUID> {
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

  public AuctionBid() {}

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

  @Column(name = "supplier_company_id", nullable = false, columnDefinition = "UUID")
  public UUID supplierCompanyId;

  public UUID getSupplierCompanyId() {
    return supplierCompanyId;
  }

  public void setSupplierCompanyId(UUID value) {
    this.supplierCompanyId = value;
  }

  @Column(
      name = "amount",
      nullable = false,
      precision = 18,
      scale = 2,
      columnDefinition = "NUMERIC(18,2)")
  public BigDecimal amount;

  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal value) {
    this.amount = value;
  }

  @Column(name = "submitted_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime submittedAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getSubmittedAt() {
    return submittedAt;
  }

  public void setSubmittedAt(OffsetDateTime value) {
    this.submittedAt = value;
  }

  @Column(name = "is_valid", nullable = false, columnDefinition = "BOOLEAN")
  public Boolean isValid = true;

  public Boolean getIsValid() {
    return isValid;
  }

  public void setIsValid(Boolean value) {
    this.isValid = value;
  }

  @Column(
      name = "rejection_reason",
      nullable = true,
      length = 1000,
      columnDefinition = "VARCHAR(1000)")
  public String rejectionReason;

  public String getRejectionReason() {
    return rejectionReason;
  }

  public void setRejectionReason(String value) {
    this.rejectionReason = value;
  }

  @Column(
      name = "idempotency_key",
      nullable = false,
      length = 100,
      columnDefinition = "VARCHAR(100)")
  public String idempotencyKey;

  public String getIdempotencyKey() {
    return idempotencyKey;
  }

  public void setIdempotencyKey(String value) {
    this.idempotencyKey = value;
  }
}
