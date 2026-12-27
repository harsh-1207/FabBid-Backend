package com.fabbid.order.purchaseorder.repository;

import com.fabbid.order.purchaseorder.entity.OrderStatusHistory;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select e from OrderStatusHistory e where e.id = :id")
  Optional<OrderStatusHistory> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<OrderStatusHistory> findAllByPurchaseOrderId(UUID purchaseOrderId);
}
