package com.fabbid.order.fulfillment.entity;

import com.fabbid.order.common.persistence.DbRules;
import com.fabbid.order.fulfillment.enums.FeedbackStatus;
import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "supplier_feedback",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_supplier_feedback_0",
          columnNames = {"purchase_order_id"})
    },
    indexes = {
      @Index(name = "ix_supplier_feedback_1", columnList = "supplier_company_id, status"),
      @Index(name = "ix_supplier_feedback_2", columnList = "buyer_company_id")
    })
@DbRules({
  "CHECK (status IN ('ACTIVE', 'INACTIVE'))",
  "CHECK (buyer_company_id <> supplier_company_id)",
  "CHECK (overall_rating BETWEEN 1 AND 5)",
  "CHECK (product_quality_rating BETWEEN 1 AND 5)",
  "CHECK (delivery_timeliness_rating BETWEEN 1 AND 5)",
  "CHECK (communication_rating BETWEEN 1 AND 5)",
  "CHECK (service_efficiency_rating BETWEEN 1 AND 5)",
  "CHECK (overall_rating * 4 = product_quality_rating + delivery_timeliness_rating +"
      + " communication_rating + service_efficiency_rating)",
  "FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE RESTRICT",
  "FOREIGN KEY (buyer_company_id) REFERENCES companies (id) ON DELETE RESTRICT",
  "FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT"
})
public class SupplierFeedback implements org.springframework.data.domain.Persistable<UUID> {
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

  public SupplierFeedback() {}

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

  @Column(
      name = "overall_rating",
      nullable = false,
      precision = 3,
      scale = 2,
      columnDefinition = "NUMERIC(3,2)")
  public BigDecimal overallRating;

  public BigDecimal getOverallRating() {
    return overallRating;
  }

  public void setOverallRating(BigDecimal value) {
    this.overallRating = value;
  }

  @Column(name = "product_quality_rating", nullable = false, columnDefinition = "SMALLINT")
  public Integer productQualityRating;

  public Integer getProductQualityRating() {
    return productQualityRating;
  }

  public void setProductQualityRating(Integer value) {
    this.productQualityRating = value;
  }

  @Column(name = "delivery_timeliness_rating", nullable = false, columnDefinition = "SMALLINT")
  public Integer deliveryTimelinessRating;

  public Integer getDeliveryTimelinessRating() {
    return deliveryTimelinessRating;
  }

  public void setDeliveryTimelinessRating(Integer value) {
    this.deliveryTimelinessRating = value;
  }

  @Column(name = "communication_rating", nullable = false, columnDefinition = "SMALLINT")
  public Integer communicationRating;

  public Integer getCommunicationRating() {
    return communicationRating;
  }

  public void setCommunicationRating(Integer value) {
    this.communicationRating = value;
  }

  @Column(name = "service_efficiency_rating", nullable = false, columnDefinition = "SMALLINT")
  public Integer serviceEfficiencyRating;

  public Integer getServiceEfficiencyRating() {
    return serviceEfficiencyRating;
  }

  public void setServiceEfficiencyRating(Integer value) {
    this.serviceEfficiencyRating = value;
  }

  @Column(name = "comments", nullable = true, length = 2000, columnDefinition = "VARCHAR(2000)")
  public String comments;

  public String getComments() {
    return comments;
  }

  public void setComments(String value) {
    this.comments = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public FeedbackStatus status = FeedbackStatus.ACTIVE;

  public FeedbackStatus getStatus() {
    return status;
  }

  public void setStatus(FeedbackStatus value) {
    this.status = value;
  }

  @Column(name = "submitted_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime submittedAt = OffsetDateTime.now(ZoneOffset.UTC);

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
