package com.fabbid.order.fulfillment.repository;

import com.fabbid.order.fulfillment.entity.SupplierFeedback;
import com.fabbid.order.fulfillment.enums.FeedbackStatus;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierFeedbackRepository extends JpaRepository<SupplierFeedback, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select e from SupplierFeedback e where e.id = :id")
  Optional<SupplierFeedback> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  SupplierFeedback findFirstByPurchaseOrderId(UUID purchaseOrderId);

  List<SupplierFeedback> findAllBySupplierCompanyIdAndStatus(
      UUID supplierCompanyId, FeedbackStatus status);
}
