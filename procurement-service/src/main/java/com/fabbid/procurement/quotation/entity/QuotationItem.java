package com.fabbid.procurement.quotation.entity;

import com.fabbid.procurement.common.persistence.DbRules;
import jakarta.persistence.*;
import java.math.*;
import java.util.*;

@Entity
@Table(
    name = "quotation_items",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_quotation_items_0",
          columnNames = {"quotation_id", "rfq_item_id"})
    },
    indexes = {@Index(name = "ix_quotation_items_1", columnList = "rfq_item_id")})
@DbRules({
  "CHECK (unit_price >= 0)",
  "CHECK (lead_time_days IS NULL OR lead_time_days >= 0)",
  "FOREIGN KEY (quotation_id) REFERENCES quotations (id) ON DELETE CASCADE",
  "FOREIGN KEY (rfq_item_id) REFERENCES rfq_items (id) ON DELETE RESTRICT"
})
public class QuotationItem implements org.springframework.data.domain.Persistable<UUID> {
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

  public QuotationItem() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "quotation_id", nullable = false, columnDefinition = "UUID")
  public UUID quotationId;

  public UUID getQuotationId() {
    return quotationId;
  }

  public void setQuotationId(UUID value) {
    this.quotationId = value;
  }

  @Column(name = "rfq_item_id", nullable = false, columnDefinition = "UUID")
  public UUID rfqItemId;

  public UUID getRfqItemId() {
    return rfqItemId;
  }

  public void setRfqItemId(UUID value) {
    this.rfqItemId = value;
  }

  @Column(
      name = "unit_price",
      nullable = false,
      precision = 18,
      scale = 2,
      columnDefinition = "NUMERIC(18,2)")
  public BigDecimal unitPrice;

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public void setUnitPrice(BigDecimal value) {
    this.unitPrice = value;
  }

  @Column(name = "lead_time_days", nullable = true, columnDefinition = "INTEGER")
  public Integer leadTimeDays;

  public Integer getLeadTimeDays() {
    return leadTimeDays;
  }

  public void setLeadTimeDays(Integer value) {
    this.leadTimeDays = value;
  }

  @Column(name = "remarks", nullable = true, length = 1000, columnDefinition = "VARCHAR(1000)")
  public String remarks;

  public String getRemarks() {
    return remarks;
  }

  public void setRemarks(String value) {
    this.remarks = value;
  }
}
