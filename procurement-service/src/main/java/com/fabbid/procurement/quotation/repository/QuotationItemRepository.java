package com.fabbid.procurement.quotation.repository;

import com.fabbid.procurement.quotation.entity.QuotationItem;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuotationItemRepository extends JpaRepository<QuotationItem, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from QuotationItem e where e.id = :id")
  Optional<QuotationItem> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<QuotationItem> findAllByQuotationId(UUID quotationId);
}
