package com.fabbid.order.purchaseorder.entity;

import com.fabbid.order.common.persistence.DbRules;
import com.fabbid.order.common.persistence.NullableUuidConverter;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "order_status_history",
    indexes = {
      @Index(name = "ix_order_status_history_1", columnList = "purchase_order_id, changed_at")
    })
@DbRules({
  "CHECK (previous_status IS NULL OR previous_status IN ('ORDER_CREATED', 'ORDER_ACCEPTED',"
      + " 'ORDER_REJECTED', 'MANUFACTURING_STARTED', 'READY_FOR_DISPATCH', 'OUT_FOR_DELIVERY',"
      + " 'DELIVERED', 'CANCELLED'))",
  "CHECK (new_status IN ('ORDER_CREATED', 'ORDER_ACCEPTED', 'ORDER_REJECTED',"
      + " 'MANUFACTURING_STARTED', 'READY_FOR_DISPATCH', 'OUT_FOR_DELIVERY', 'DELIVERED',"
      + " 'CANCELLED'))",
  "CHECK (previous_status IS NULL OR previous_status <> new_status)",
  "CHECK (new_status NOT IN ('ORDER_REJECTED','CANCELLED') OR (remarks IS NOT NULL AND"
      + " LENGTH(TRIM(remarks)) > 0))",
  "FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE",
  "FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class OrderStatusHistory implements org.springframework.data.domain.Persistable<UUID> {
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

  public OrderStatusHistory() {}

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
  @Column(name = "previous_status", nullable = true, length = 30, columnDefinition = "VARCHAR(30)")
  public OrderStatus previousStatus;

  public OrderStatus getPreviousStatus() {
    return previousStatus;
  }

  public void setPreviousStatus(OrderStatus value) {
    this.previousStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "new_status", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public OrderStatus newStatus;

  public OrderStatus getNewStatus() {
    return newStatus;
  }

  public void setNewStatus(OrderStatus value) {
    this.newStatus = value;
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
