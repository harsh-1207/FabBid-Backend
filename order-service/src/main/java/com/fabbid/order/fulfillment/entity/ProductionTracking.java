package com.fabbid.order.fulfillment.entity;

import com.fabbid.order.common.persistence.DbRules;
import com.fabbid.order.fulfillment.enums.ProductionStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "production_tracking",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_production_tracking_0",
          columnNames = {"purchase_order_id"})
    })
@DbRules({
  "CHECK (production_status IN ('ORDER_ACCEPTED', 'IN_PRODUCTION', 'DISPATCHED'))",
  "CHECK (actual_completion_date IS NULL OR actual_completion_date >= CAST(created_at AS DATE))",
  "FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE"
})
public class ProductionTracking implements org.springframework.data.domain.Persistable<UUID> {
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

  public ProductionTracking() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "purchase_order_id", nullable = false, columnDefinition = "UUID")
  public UUID purchaseOrderId;

  public UUID getPurchaseOrderId() {
    return purchaseOrderId;
  }

  public void setPurchaseOrderId(UUID value) {
    this.purchaseOrderId = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(
      name = "production_status",
      nullable = false,
      length = 30,
      columnDefinition = "VARCHAR(30)")
  public ProductionStatus productionStatus = ProductionStatus.ORDER_ACCEPTED;

  public ProductionStatus getProductionStatus() {
    return productionStatus;
  }

  public void setProductionStatus(ProductionStatus value) {
    this.productionStatus = value;
  }

  @Column(name = "expected_completion_date", nullable = true, columnDefinition = "DATE")
  public LocalDate expectedCompletionDate;

  public LocalDate getExpectedCompletionDate() {
    return expectedCompletionDate;
  }

  public void setExpectedCompletionDate(LocalDate value) {
    this.expectedCompletionDate = value;
  }

  @Column(name = "actual_completion_date", nullable = true, columnDefinition = "DATE")
  public LocalDate actualCompletionDate;

  public LocalDate getActualCompletionDate() {
    return actualCompletionDate;
  }

  public void setActualCompletionDate(LocalDate value) {
    this.actualCompletionDate = value;
  }

  @Column(name = "remarks", nullable = true, length = 2000, columnDefinition = "VARCHAR(2000)")
  public String remarks;

  public String getRemarks() {
    return remarks;
  }

  public void setRemarks(String value) {
    this.remarks = value;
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
