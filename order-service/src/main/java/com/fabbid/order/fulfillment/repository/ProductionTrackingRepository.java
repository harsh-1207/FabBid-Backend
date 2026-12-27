package com.fabbid.order.fulfillment.repository;

import com.fabbid.order.fulfillment.entity.ProductionTracking;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductionTrackingRepository extends JpaRepository<ProductionTracking, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select e from ProductionTracking e where e.id = :id")
  Optional<ProductionTracking> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  ProductionTracking findFirstByPurchaseOrderId(UUID purchaseOrderId);
}
