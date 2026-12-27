package com.fabbid.auction.bidding.entity;

import com.fabbid.auction.bidding.enums.ParticipantStatus;
import com.fabbid.auction.common.persistence.DbRules;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "auction_participants",
    indexes = {@Index(name = "ix_auction_participants_1", columnList = "supplier_company_id")})
@DbRules({
  "CHECK (participant_status IN ('ENROLLED', 'JOINED'))",
  "FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE CASCADE",
  "FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT"
})
@IdClass(AuctionParticipantId.class)
public class AuctionParticipant
    implements org.springframework.data.domain.Persistable<AuctionParticipantId> {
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

  @Override
  public AuctionParticipantId getId() {
    return new AuctionParticipantId(auctionId, supplierCompanyId);
  }

  public AuctionParticipant() {}

  @Id
  @Column(name = "auction_id", nullable = false, columnDefinition = "UUID")
  public UUID auctionId;

  public UUID getAuctionId() {
    return auctionId;
  }

  public void setAuctionId(UUID value) {
    this.auctionId = value;
  }

  @Id
  @Column(name = "supplier_company_id", nullable = false, columnDefinition = "UUID")
  public UUID supplierCompanyId;

  public UUID getSupplierCompanyId() {
    return supplierCompanyId;
  }

  public void setSupplierCompanyId(UUID value) {
    this.supplierCompanyId = value;
  }

  @Column(name = "enrolled_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime enrolledAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getEnrolledAt() {
    return enrolledAt;
  }

  public void setEnrolledAt(OffsetDateTime value) {
    this.enrolledAt = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(
      name = "participant_status",
      nullable = false,
      length = 20,
      columnDefinition = "VARCHAR(20)")
  public ParticipantStatus participantStatus = ParticipantStatus.ENROLLED;

  public ParticipantStatus getParticipantStatus() {
    return participantStatus;
  }

  public void setParticipantStatus(ParticipantStatus value) {
    this.participantStatus = value;
  }
}
