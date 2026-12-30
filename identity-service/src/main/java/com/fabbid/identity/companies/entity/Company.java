package com.fabbid.identity.companies.entity;

import com.fabbid.identity.common.persistence.DbRules;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(
    name = "companies",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_companies_0",
          columnNames = {"gst_number"}),
      @UniqueConstraint(
          name = "uq_companies_1",
          columnNames = {"registration_number"}),
      @UniqueConstraint(
          name = "uq_companies_2",
          columnNames = {"email"})
    },
    indexes = {
      @Index(
          name = "ix_companies_1",
          columnList = "company_role, status, verification_status, industry")
    })
@DbRules({
  "CHECK (email = LOWER(email))",
  "CHECK (company_role IN ('BUYER', 'SUPPLIER', 'ADMIN'))",
  "CHECK (industry IS NULL OR industry IN ('STEEL', 'IRON', 'ALUMINIUM', 'COPPER', 'PLASTICS',"
      + " 'RUBBER', 'TEXTILES', 'CHEMICALS', 'ELECTRONICS', 'MACHINERY', 'AUTOMOTIVE',"
      + " 'CONSTRUCTION_MATERIALS', 'PACKAGING'))",
  "CHECK (verification_status IN ('NOT_SUBMITTED', 'PENDING', 'APPROVED', 'REJECTED'))",
  "CHECK (status IN ('ACTIVE', 'INACTIVE'))",
  "CHECK (company_role <> 'SUPPLIER' OR industry IS NOT NULL)",
  "CHECK (company_role <> 'ADMIN' OR industry IS NULL)",
  "CHECK (company_role = 'ADMIN' OR (gst_number IS NOT NULL AND LENGTH(TRIM(gst_number)) > 0 AND registration_number IS NOT NULL AND LENGTH(TRIM(registration_number)) > 0))",
  "CHECK (version >= 0)"
})
public class Company implements org.springframework.data.domain.Persistable<UUID> {
  @Transient private boolean newEntity = true;

  @Override
  public boolean isNew() {
    return newEntity;
  }

  @PostPersist
  @PostLoad
  public void markNotNew() {
    newEntity = false;
  }

  public Company() {}

  @Id
  @Column(name = "id", nullable = false, columnDefinition = "UUID")
  public UUID id = UUID.randomUUID();

  public UUID getId() {
    return id;
  }

  public void setId(UUID value) {
    this.id = value;
  }

  @Column(name = "company_name", nullable = false, length = 200, columnDefinition = "VARCHAR(200)")
  public String companyName;

  public String getCompanyName() {
    return companyName;
  }

  public void setCompanyName(String value) {
    this.companyName = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "company_role", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public CompanyRole companyRole;

  public CompanyRole getCompanyRole() {
    return companyRole;
  }

  public void setCompanyRole(CompanyRole value) {
    this.companyRole = value;
  }

  @Column(name = "gst_number", nullable = true, length = 15, columnDefinition = "VARCHAR(15)")
  public String gstNumber;

  public String getGstNumber() {
    return gstNumber;
  }

  public void setGstNumber(String value) {
    this.gstNumber = value;
  }

  @Column(
      name = "registration_number",
      nullable = true,
      length = 100,
      columnDefinition = "VARCHAR(100)")
  public String registrationNumber;

  public String getRegistrationNumber() {
    return registrationNumber;
  }

  public void setRegistrationNumber(String value) {
    this.registrationNumber = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "industry", nullable = true, length = 50, columnDefinition = "VARCHAR(50)")
  public Industry industry;

  public Industry getIndustry() {
    return industry;
  }

  public void setIndustry(Industry value) {
    this.industry = value;
  }

  @Column(name = "website", nullable = true, length = 500, columnDefinition = "VARCHAR(500)")
  public String website;

  public String getWebsite() {
    return website;
  }

  public void setWebsite(String value) {
    this.website = value;
  }

  @Column(name = "email", nullable = false, length = 255, columnDefinition = "VARCHAR(255)")
  public String email;

  public String getEmail() {
    return email;
  }

  public void setEmail(String value) {
    this.email = value;
  }

  @Column(name = "password_hash", nullable = false, length = 255, columnDefinition = "VARCHAR(255)")
  @com.fasterxml.jackson.annotation.JsonIgnore
  public String passwordHash;

  @com.fasterxml.jackson.annotation.JsonIgnore
  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String value) {
    this.passwordHash = value;
  }

  @Column(name = "contact_number", nullable = true, length = 20, columnDefinition = "VARCHAR(20)")
  public String contactNumber;

  public String getContactNumber() {
    return contactNumber;
  }

  public void setContactNumber(String value) {
    this.contactNumber = value;
  }

  @Column(name = "address_line_1", nullable = true, length = 255, columnDefinition = "VARCHAR(255)")
  public String addressLine1;

  public String getAddressLine1() {
    return addressLine1;
  }

  public void setAddressLine1(String value) {
    this.addressLine1 = value;
  }

  @Column(name = "address_line_2", nullable = true, length = 255, columnDefinition = "VARCHAR(255)")
  public String addressLine2;

  public String getAddressLine2() {
    return addressLine2;
  }

  public void setAddressLine2(String value) {
    this.addressLine2 = value;
  }

  @Column(name = "city", nullable = true, length = 100, columnDefinition = "VARCHAR(100)")
  public String city;

  public String getCity() {
    return city;
  }

  public void setCity(String value) {
    this.city = value;
  }

  @Column(name = "state_name", nullable = true, length = 100, columnDefinition = "VARCHAR(100)")
  public String stateName;

  public String getStateName() {
    return stateName;
  }

  public void setStateName(String value) {
    this.stateName = value;
  }

  @Column(name = "postal_code", nullable = true, length = 20, columnDefinition = "VARCHAR(20)")
  public String postalCode;

  public String getPostalCode() {
    return postalCode;
  }

  public void setPostalCode(String value) {
    this.postalCode = value;
  }

  @Column(name = "country", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
  public String country = "India";

  public String getCountry() {
    return country;
  }

  public void setCountry(String value) {
    this.country = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(
      name = "verification_status",
      nullable = false,
      length = 20,
      columnDefinition = "VARCHAR(20)")
  public VerificationStatus verificationStatus = VerificationStatus.NOT_SUBMITTED;

  public VerificationStatus getVerificationStatus() {
    return verificationStatus;
  }

  public void setVerificationStatus(VerificationStatus value) {
    this.verificationStatus = value;
  }

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
  public CompanyStatus status = CompanyStatus.ACTIVE;

  public CompanyStatus getStatus() {
    return status;
  }

  public void setStatus(CompanyStatus value) {
    this.status = value;
  }

  @Column(name = "email_verified", nullable = false, columnDefinition = "BOOLEAN")
  public Boolean emailVerified = false;

  public Boolean getEmailVerified() {
    return emailVerified;
  }

  public void setEmailVerified(Boolean value) {
    this.emailVerified = value;
  }

  @Column(name = "last_login_at", nullable = true, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime lastLoginAt;

  public OffsetDateTime getLastLoginAt() {
    return lastLoginAt;
  }

  public void setLastLoginAt(OffsetDateTime value) {
    this.lastLoginAt = value;
  }

  @Version
  @Column(name = "version", nullable = false, columnDefinition = "BIGINT")
  public Long version = 0L;

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long value) {
    this.version = value;
  }

  @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(OffsetDateTime value) {
    this.createdAt = value;
  }

  @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  public OffsetDateTime updatedAt = OffsetDateTime.now(ZoneOffset.UTC);

  public OffsetDateTime getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(OffsetDateTime value) {
    this.updatedAt = value;
  }
}
