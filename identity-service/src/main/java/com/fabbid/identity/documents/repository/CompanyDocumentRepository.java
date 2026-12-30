package com.fabbid.identity.documents.repository;

import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fabbid.identity.documents.enums.CompanyDocumentType;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyDocumentRepository extends JpaRepository<CompanyDocument, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from CompanyDocument e where e.id = :id")
  Optional<CompanyDocument> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<CompanyDocument> findAllByCompanyId(UUID companyId);

  CompanyDocument findFirstByCompanyIdAndDocumentType(
      UUID companyId, CompanyDocumentType documentType);
}
