package com.fabbid.procurement.quotation.entity;

import com.fabbid.procurement.common.persistence.DbRules;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "quotations",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_quotations_0",
          columnNames = {"quote_number"}),
      @UniqueConstraint(
          name = "uq_quotations_1",
          columnNames = {"rfq_id", "supplier_company_id"})
    },
    indexes = {
      @Index(name = "ix_quotations_1", columnList = "supplier_company_id, quotation_status"),
      @Index(name = "ix_quotations_2", columnList = "rfq_id, quotation_status")
    })
@DbRules({
  "CHECK (quotation_status IN ('DRAFT', 'SUBMITTED', 'WITHDRAWN', 'ACCEPTED'))",
  "CHECK (quotation_status NOT IN ('SUBMITTED','ACCEPTED') OR submitted_at IS NOT NULL)",
  "CHECK (version >= 0)",
  "FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE RESTRICT",
  "FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class Quotation implements org.springframework.data.domain.Persistable<UUID> {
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

  public Quotation() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "quote_number", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public String quoteNumber;

  public String getQuoteNumber() {
    return quoteNumber;
  }

  public void setQuoteNumber(String value) {
    this.quoteNumber = value;
  }

  @Column(name = "rfq_id", nullable = false, columnDefinition = "UUID")
  public UUID rfqId;

  public UUID getRfqId() {
    return rfqId;
  }

  public void setRfqId(UUID value) {
    this.rfqId = value;
  }

  @Column(name = "supplier_company_id", nullable = false, columnDefinition = "UUID")
  public UUID supplierCompanyId;

  public UUID getSupplierCompanyId() {
    return supplierCompanyId;
  }

  public void setSupplierCompanyId(UUID value) {
    this.supplierCompanyId = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(
      name = "quotation_status",
      nullable = false,
      length = 20,
      columnDefinition = "VARCHAR(20)")
  public QuotationStatus quotationStatus = QuotationStatus.DRAFT;

  public QuotationStatus getQuotationStatus() {
    return quotationStatus;
  }

  public void setQuotationStatus(QuotationStatus value) {
    this.quotationStatus = value;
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

  @Column(name = "submitted_at", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime submittedAt;

  public OffsetDateTime getSubmittedAt() {
    return submittedAt;
  }

  public void setSubmittedAt(OffsetDateTime value) {
    this.submittedAt = value;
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
