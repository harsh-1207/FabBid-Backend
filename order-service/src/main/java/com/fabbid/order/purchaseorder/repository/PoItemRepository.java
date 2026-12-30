package com.fabbid.order.purchaseorder.repository;

import com.fabbid.order.purchaseorder.entity.PoItem;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PoItemRepository extends JpaRepository<PoItem, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from PoItem e where e.id = :id")
  Optional<PoItem> findLockedById(@org.springframework.data.repository.query.Param("id") UUID id);

  List<PoItem> findAllByPurchaseOrderId(UUID purchaseOrderId);
}
