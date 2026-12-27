package com.fabbid.order.purchaseorder.repository;

import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from PurchaseOrder e where e.id = :id")
  Optional<PurchaseOrder> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  PurchaseOrder findFirstByAuctionId(UUID auctionId);

  PurchaseOrder findFirstByAuctionIdOrRfqIdOrQuotationId(
      UUID auctionId, UUID rfqId, UUID quotationId);

  List<PurchaseOrder> findAllByOrderStatusAndCreatedAtLessThanEqual(
      OrderStatus orderStatus, OffsetDateTime createdAt);

  PurchaseOrder findFirstByRfqId(UUID rfqId);
}
