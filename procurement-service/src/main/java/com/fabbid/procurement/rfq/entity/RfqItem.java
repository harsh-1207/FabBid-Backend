package com.fabbid.procurement.rfq.entity;

import com.fabbid.procurement.common.persistence.DbRules;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "rfq_items",
    indexes = {@Index(name = "ix_rfq_items_1", columnList = "rfq_id")})
@DbRules({
  "CHECK (quantity > 0)",
  "CHECK (target_unit_price IS NULL OR target_unit_price >= 0)",
  "FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE CASCADE"
})
public class RfqItem implements org.springframework.data.domain.Persistable<UUID> {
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

  public RfqItem() {}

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

  @Column(name = "item_name", nullable = false, length = 255, columnDefinition = "VARCHAR(255)")
  public String itemName;

  public String getItemName() {
    return itemName;
  }

  public void setItemName(String value) {
    this.itemName = value;
  }

  @Column(name = "description", nullable = true, columnDefinition = "TEXT")
  public String description;

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    this.description = value;
  }

  @Column(
      name = "quantity",
      nullable = false,
      precision = 15,
      scale = 3,
      columnDefinition = "NUMERIC(15,3)")
  public BigDecimal quantity;

  public BigDecimal getQuantity() {
    return quantity;
  }

  public void setQuantity(BigDecimal value) {
    this.quantity = value;
  }

  @Column(
      name = "target_unit_price",
      nullable = true,
      precision = 18,
      scale = 2,
      columnDefinition = "NUMERIC(18,2)")
  public BigDecimal targetUnitPrice;

  public BigDecimal getTargetUnitPrice() {
    return targetUnitPrice;
  }

  public void setTargetUnitPrice(BigDecimal value) {
    this.targetUnitPrice = value;
  }

  @Column(name = "technical_specification", nullable = true, columnDefinition = "TEXT")
  public String technicalSpecification;

  public String getTechnicalSpecification() {
    return technicalSpecification;
  }

  public void setTechnicalSpecification(String value) {
    this.technicalSpecification = value;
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
