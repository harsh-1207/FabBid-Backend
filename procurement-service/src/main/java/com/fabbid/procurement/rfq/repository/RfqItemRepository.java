package com.fabbid.procurement.rfq.repository;

import com.fabbid.procurement.rfq.entity.RfqItem;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfqItemRepository extends JpaRepository<RfqItem, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from RfqItem e where e.id = :id")
  Optional<RfqItem> findLockedById(@org.springframework.data.repository.query.Param("id") UUID id);

  List<RfqItem> findAllByRfqId(UUID rfqId);
}
