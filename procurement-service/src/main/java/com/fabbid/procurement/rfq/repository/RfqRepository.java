package com.fabbid.procurement.rfq.repository;

import com.fabbid.procurement.rfq.entity.Rfq;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfqRepository extends JpaRepository<Rfq, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from Rfq e where e.id = :id")
  Optional<Rfq> findLockedById(@org.springframework.data.repository.query.Param("id") UUID id);

  List<Rfq> findAllByRfqStatusAndQuotationSubmittionDeadlineLessThanEqual(
      RfqStatus rfqStatus, OffsetDateTime quotationSubmittionDeadline);
}
