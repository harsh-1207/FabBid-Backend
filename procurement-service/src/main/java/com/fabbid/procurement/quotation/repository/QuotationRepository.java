package com.fabbid.procurement.quotation.repository;

import com.fabbid.procurement.quotation.entity.Quotation;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuotationRepository extends JpaRepository<Quotation, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from Quotation e where e.id = :id")
  Optional<Quotation> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  Quotation findFirstByRfqIdAndSupplierCompanyId(UUID rfqId, UUID supplierCompanyId);

  List<Quotation> findAllByRfqId(UUID rfqId);
}
