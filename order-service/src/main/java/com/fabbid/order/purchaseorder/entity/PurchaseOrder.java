package com.fabbid.order.purchaseorder.entity;

import com.fabbid.order.common.persistence.DbRules;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "purchase_orders",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_purchase_orders_0",
          columnNames = {"po_number"}),
      @UniqueConstraint(
          name = "uq_purchase_orders_1",
          columnNames = {"rfq_id"}),
      @UniqueConstraint(
          name = "uq_purchase_orders_2",
          columnNames = {"quotation_id"}),
      @UniqueConstraint(
          name = "uq_purchase_orders_3",
          columnNames = {"auction_id"})
    },
    indexes = {
      @Index(name = "ix_purchase_orders_1", columnList = "buyer_company_id, order_status"),
      @Index(name = "ix_purchase_orders_2", columnList = "supplier_company_id, order_status"),
      @Index(name = "ix_purchase_orders_3", columnList = "order_status, created_at")
    })
@DbRules({
  "CHECK (order_status IN ('ORDER_CREATED', 'ORDER_ACCEPTED', 'ORDER_REJECTED',"
      + " 'MANUFACTURING_STARTED', 'OUT_FOR_DELIVERY', 'DELIVERED',"
      + " 'CANCELLED'))",
  "CHECK (buyer_company_id <> supplier_company_id)",
  "CHECK (total_value >= 0)",
  "CHECK (expected_delivery_date IS NULL OR expected_delivery_date >= order_date)",
  "CHECK (version >= 0)",
  "CHECK (LENGTH(currency_code) = 3 AND currency_code = UPPER(currency_code))",
  "FOREIGN KEY (buyer_company_id) REFERENCES companies (id) ON DELETE RESTRICT",
  "FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT",
  "FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE RESTRICT",
  "FOREIGN KEY (quotation_id) REFERENCES quotations (id) ON DELETE RESTRICT",
  "FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE RESTRICT"
})
public class PurchaseOrder implements org.springframework.data.domain.Persistable<UUID> {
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

  public PurchaseOrder() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "po_number", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public String poNumber;

  public String getPoNumber() {
    return poNumber;
  }

  public void setPoNumber(String value) {
    this.poNumber = value;
  }

  @Column(name = "buyer_company_id", nullable = false, columnDefinition = "UUID")
  public UUID buyerCompanyId;

  public UUID getBuyerCompanyId() {
    return buyerCompanyId;
  }

  public void setBuyerCompanyId(UUID value) {
    this.buyerCompanyId = value;
  }

  @Column(name = "supplier_company_id", nullable = false, columnDefinition = "UUID")
  public UUID supplierCompanyId;

  public UUID getSupplierCompanyId() {
    return supplierCompanyId;
  }

  public void setSupplierCompanyId(UUID value) {
    this.supplierCompanyId = value;
  }

  @Column(name = "rfq_id", nullable = false, columnDefinition = "UUID")
  public UUID rfqId;

  public UUID getRfqId() {
    return rfqId;
  }

  public void setRfqId(UUID value) {
    this.rfqId = value;
  }

  @Column(name = "quotation_id", nullable = false, columnDefinition = "UUID")
  public UUID quotationId;

  public UUID getQuotationId() {
    return quotationId;
  }

  public void setQuotationId(UUID value) {
    this.quotationId = value;
  }

  @Column(name = "auction_id", nullable = false, columnDefinition = "UUID")
  public UUID auctionId;

  public UUID getAuctionId() {
    return auctionId;
  }

  public void setAuctionId(UUID value) {
    this.auctionId = value;
  }

  @Column(name = "order_date", nullable = false, columnDefinition = "DATE")
  public LocalDate orderDate = LocalDate.now(ZoneOffset.UTC);

  public LocalDate getOrderDate() {
    return orderDate;
  }

  public void setOrderDate(LocalDate value) {
    this.orderDate = value;
  }

  @Column(name = "expected_delivery_date", nullable = true, columnDefinition = "DATE")
  public LocalDate expectedDeliveryDate;

  public LocalDate getExpectedDeliveryDate() {
    return expectedDeliveryDate;
  }

  public void setExpectedDeliveryDate(LocalDate value) {
    this.expectedDeliveryDate = value;
  }

  @Column(name = "delivery_address", nullable = true, columnDefinition = "TEXT")
  public String deliveryAddress;

  public String getDeliveryAddress() {
    return deliveryAddress;
  }

  public void setDeliveryAddress(String value) {
    this.deliveryAddress = value;
  }

  @Column(
      name = "total_value",
      nullable = false,
      precision = 18,
      scale = 2,
      columnDefinition = "NUMERIC(18,2)")
  public BigDecimal totalValue;

  public BigDecimal getTotalValue() {
    return totalValue;
  }

  public void setTotalValue(BigDecimal value) {
    this.totalValue = value;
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
  @Column(name = "order_status", nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
  public OrderStatus orderStatus = OrderStatus.ORDER_CREATED;

  public OrderStatus getOrderStatus() {
    return orderStatus;
  }

  public void setOrderStatus(OrderStatus value) {
    this.orderStatus = value;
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
