package com.fabbid.procurement.rfq.repository;

import com.fabbid.procurement.rfq.entity.RfqDocument;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfqDocumentRepository extends JpaRepository<RfqDocument, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from RfqDocument e where e.id = :id")
  Optional<RfqDocument> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<RfqDocument> findAllByRfqItemId(UUID rfqItemId);
}
