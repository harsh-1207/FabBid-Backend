package com.fabbid.identity.companies.repository;

import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from Company e where e.id = :id")
  Optional<Company> findLockedById(@org.springframework.data.repository.query.Param("id") UUID id);

  Company findFirstByCompanyRole(CompanyRole companyRole);

  Company findFirstByEmail(String email);

  boolean existsByGstNumber(String gstNumber);
  boolean existsByRegistrationNumber(String registrationNumber);
  boolean existsByGstNumberAndIdNot(String gstNumber, UUID id);
  boolean existsByRegistrationNumberAndIdNot(String registrationNumber, UUID id);

  List<Company> findAllByCompanyRoleAndStatus(CompanyRole companyRole, CompanyStatus status);

  List<Company> findAllByCompanyRoleAndIndustryAndStatusAndVerificationStatus(
      CompanyRole companyRole,
      Industry industry,
      CompanyStatus status,
      VerificationStatus verificationStatus);
}
