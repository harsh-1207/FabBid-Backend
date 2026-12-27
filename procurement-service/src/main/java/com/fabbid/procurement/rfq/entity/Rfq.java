package com.fabbid.procurement.rfq.entity;

import com.fabbid.procurement.common.persistence.DbRules;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "rfqs",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_rfqs_0",
          columnNames = {"rfq_number"})
    },
    indexes = {
      @Index(name = "ix_rfqs_1", columnList = "buyer_company_id, rfq_status"),
      @Index(name = "ix_rfqs_2", columnList = "industry, rfq_status, quotation_submittion_deadline")
    })
@DbRules({
  "CHECK (industry IN ('STEEL', 'IRON', 'ALUMINIUM', 'COPPER', 'PLASTICS', 'RUBBER', 'TEXTILES',"
      + " 'CHEMICALS', 'ELECTRONICS', 'MACHINERY', 'AUTOMOTIVE', 'CONSTRUCTION_MATERIALS',"
      + " 'PACKAGING'))",
  "CHECK (rfq_status IN ('DRAFT', 'PUBLISHED', 'OPEN', 'CLOSED', 'CANCELLED', 'AWARDED'))",
  "CHECK (budget_amount IS NULL OR budget_amount >= 0)",
  "CHECK (quotation_submittion_deadline >= created_at)",
  "CHECK (version >= 0)",
  "CHECK (LENGTH(currency_code) = 3 AND currency_code = UPPER(currency_code))",
  "FOREIGN KEY (buyer_company_id) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class Rfq implements org.springframework.data.domain.Persistable<UUID> {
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

  public Rfq() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "rfq_number", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public String rfqNumber;

  public String getRfqNumber() {
    return rfqNumber;
  }

  public void setRfqNumber(String value) {
    this.rfqNumber = value;
  }

  @Column(name = "buyer_company_id", nullable = false, columnDefinition = "UUID")
  public UUID buyerCompanyId;

  public UUID getBuyerCompanyId() {
    return buyerCompanyId;
  }

  public void setBuyerCompanyId(UUID value) {
    this.buyerCompanyId = value;
  }

  @Column(name = "title", nullable = false, length = 255, columnDefinition = "VARCHAR(255)")
  public String title;

  public String getTitle() {
    return title;
  }

  public void setTitle(String value) {
    this.title = value;
  }

  @Column(name = "description", nullable = false, columnDefinition = "TEXT")
  public String description;

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    this.description = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "industry", nullable = false, length = 50, columnDefinition = "VARCHAR(50)")
  public Industry industry;

  public Industry getIndustry() {
    return industry;
  }

  public void setIndustry(Industry value) {
    this.industry = value;
  }

  @Column(name = "currency_code", nullable = false, length = 3, columnDefinition = "VARCHAR(3)")
  public String currencyCode;

  public String getCurrencyCode() {
    return currencyCode;
  }

  public void setCurrencyCode(String value) {
    this.currencyCode = value;
  }

  @Column(
      name = "quotation_submittion_deadline",
      nullable = false,
      columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime quotationSubmittionDeadline;

  public OffsetDateTime getQuotationSubmittionDeadline() {
    return quotationSubmittionDeadline;
  }

  public void setQuotationSubmittionDeadline(OffsetDateTime value) {
    this.quotationSubmittionDeadline = value;
  }

  @Column(name = "expected_delivery_date", nullable = true, columnDefinition = "DATE")
  public LocalDate expectedDeliveryDate;

  public LocalDate getExpectedDeliveryDate() {
    return expectedDeliveryDate;
  }

  public void setExpectedDeliveryDate(LocalDate value) {
    this.expectedDeliveryDate = value;
  }

  @Column(
      name = "budget_amount",
      nullable = true,
      precision = 18,
      scale = 2,
      columnDefinition = "NUMERIC(18,2)")
  public BigDecimal budgetAmount;

  public BigDecimal getBudgetAmount() {
    return budgetAmount;
  }

  public void setBudgetAmount(BigDecimal value) {
    this.budgetAmount = value;
  }

  @Column(
      name = "delivery_location",
      nullable = true,
      length = 500,
      columnDefinition = "VARCHAR(500)")
  public String deliveryLocation;

  public String getDeliveryLocation() {
    return deliveryLocation;
  }

  public void setDeliveryLocation(String value) {
    this.deliveryLocation = value;
  }

  @Column(name = "terms_and_conditions", nullable = true, columnDefinition = "TEXT")
  public String termsAndConditions;

  public String getTermsAndConditions() {
    return termsAndConditions;
  }

  public void setTermsAndConditions(String value) {
    this.termsAndConditions = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "rfq_status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public RfqStatus rfqStatus = RfqStatus.DRAFT;

  public RfqStatus getRfqStatus() {
    return rfqStatus;
  }

  public void setRfqStatus(RfqStatus value) {
    this.rfqStatus = value;
  }

  @Column(name = "published_at", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime publishedAt;

  public OffsetDateTime getPublishedAt() {
    return publishedAt;
  }

  public void setPublishedAt(OffsetDateTime value) {
    this.publishedAt = value;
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
