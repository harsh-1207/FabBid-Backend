package com.fabbid.procurement.rfq.repository;

import com.fabbid.procurement.rfq.entity.RfqStatusHistory;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfqStatusHistoryRepository extends JpaRepository<RfqStatusHistory, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select e from RfqStatusHistory e where e.id = :id")
  Optional<RfqStatusHistory> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<RfqStatusHistory> findAllByRfqId(UUID rfqId);
}
