package com.fabbid.identity.companies.repository;

import com.fabbid.identity.companies.entity.CompanyVerificationHistory;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyVerificationHistoryRepository
    extends JpaRepository<CompanyVerificationHistory, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select e from CompanyVerificationHistory e where e.id = :id")
  Optional<CompanyVerificationHistory> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<CompanyVerificationHistory> findAllByCompanyId(UUID companyId);
}
