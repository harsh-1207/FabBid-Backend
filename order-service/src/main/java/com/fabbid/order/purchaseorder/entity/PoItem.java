package com.fabbid.order.purchaseorder.entity;

import com.fabbid.order.common.persistence.DbRules;
import jakarta.persistence.*;
import java.math.*;
import java.util.*;

@Entity
@Table(
    name = "po_items",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_po_items_0",
          columnNames = {"rfq_item_id"}),
      @UniqueConstraint(
          name = "uq_po_items_1",
          columnNames = {"purchase_order_id", "rfq_item_id"})
    },
    indexes = {@Index(name = "ix_po_items_1", columnList = "rfq_item_id")})
@DbRules({
  "CHECK (quantity > 0)",
  "CHECK (unit_price >= 0 AND total_price >= 0)",
  "FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE",
  "FOREIGN KEY (rfq_item_id) REFERENCES rfq_items (id) ON DELETE RESTRICT"
})
public class PoItem implements org.springframework.data.domain.Persistable<UUID> {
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

  public PoItem() {}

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

  @Column(name = "rfq_item_id", nullable = false, columnDefinition = "UUID")
  public UUID rfqItemId;

  public UUID getRfqItemId() {
    return rfqItemId;
  }

  public void setRfqItemId(UUID value) {
    this.rfqItemId = value;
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
      name = "unit_price",
      nullable = false,
      precision = 18,
      scale = 6,
      columnDefinition = "NUMERIC(18,6)")
  public BigDecimal unitPrice;

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public void setUnitPrice(BigDecimal value) {
    this.unitPrice = value;
  }

  @Column(
      name = "total_price",
      nullable = false,
      precision = 18,
      scale = 2,
      columnDefinition = "NUMERIC(18,2)")
  public BigDecimal totalPrice;

  public BigDecimal getTotalPrice() {
    return totalPrice;
  }

  public void setTotalPrice(BigDecimal value) {
    this.totalPrice = value;
  }
}
