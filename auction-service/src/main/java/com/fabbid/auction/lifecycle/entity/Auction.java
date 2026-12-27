package com.fabbid.auction.lifecycle.entity;

import com.fabbid.auction.common.persistence.DbRules;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "auctions",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_auctions_0",
          columnNames = {"auction_number"}),
      @UniqueConstraint(
          name = "uq_auctions_1",
          columnNames = {"rfq_id"})
    },
    indexes = {
      @Index(name = "ix_auctions_1", columnList = "auction_status, start_time"),
      @Index(name = "ix_auctions_2", columnList = "auction_status, end_time")
    })
@DbRules({
  "CHECK (auction_status IN ('SCHEDULED', 'LIVE', 'CLOSED', 'COMPLETED', 'CANCELLED'))",
  "CHECK (end_time > start_time)",
  "CHECK (minimum_decrement > 0)",
  "CHECK (version >= 0)",
  "CHECK (LENGTH(currency_code) = 3 AND currency_code = UPPER(currency_code))",
  "FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE RESTRICT"
})
public class Auction implements org.springframework.data.domain.Persistable<UUID> {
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

  public Auction() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "auction_number", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public String auctionNumber;

  public String getAuctionNumber() {
    return auctionNumber;
  }

  public void setAuctionNumber(String value) {
    this.auctionNumber = value;
  }

  @Column(name = "rfq_id", nullable = false, columnDefinition = "UUID")
  public UUID rfqId;

  public UUID getRfqId() {
    return rfqId;
  }

  public void setRfqId(UUID value) {
    this.rfqId = value;
  }

  @Column(name = "start_time", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime startTime;

  public OffsetDateTime getStartTime() {
    return startTime;
  }

  public void setStartTime(OffsetDateTime value) {
    this.startTime = value;
  }

  @Column(name = "end_time", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime endTime;

  public OffsetDateTime getEndTime() {
    return endTime;
  }

  public void setEndTime(OffsetDateTime value) {
    this.endTime = value;
  }

  @Column(
      name = "minimum_decrement",
      nullable = false,
      precision = 18,
      scale = 2,
      columnDefinition = "NUMERIC(18,2)")
  public BigDecimal minimumDecrement;

  public BigDecimal getMinimumDecrement() {
    return minimumDecrement;
  }

  public void setMinimumDecrement(BigDecimal value) {
    this.minimumDecrement = value;
  }

  @Column(name = "currency_code", nullable = false, length = 3, columnDefinition = "VARCHAR(3)")
  public String currencyCode;

  public String getCurrencyCode() {
    return currencyCode;
  }

  public void setCurrencyCode(String value) {
    this.currencyCode = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "auction_status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public AuctionStatus auctionStatus = AuctionStatus.SCHEDULED;

  public AuctionStatus getAuctionStatus() {
    return auctionStatus;
  }

  public void setAuctionStatus(AuctionStatus value) {
    this.auctionStatus = value;
  }

  @Column(name = "remarks", nullable = true, length = 2000, columnDefinition = "VARCHAR(2000)")
  public String remarks;

  public String getRemarks() {
    return remarks;
  }

  public void setRemarks(String value) {
    this.remarks = value;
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

  @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(OffsetDateTime value) {
    this.createdAt = value;
  }

  @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime updatedAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(OffsetDateTime value) {
    this.updatedAt = value;
  }
}
