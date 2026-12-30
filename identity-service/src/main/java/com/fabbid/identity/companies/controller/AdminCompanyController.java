package com.fabbid.identity.companies.controller;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.common.dto.response.PageResponse;
import com.fabbid.identity.companies.dto.mapper.CompaniesResponseMapper;
import com.fabbid.identity.companies.dto.request.CompanyDecisionRequest;
import com.fabbid.identity.companies.dto.response.CompanyResponse;
import com.fabbid.identity.companies.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.service.AdminCompanyService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class AdminCompanyController {
  private final AdminCompanyService service;
  private final CompaniesResponseMapper responseMapper;

  public AdminCompanyController(AdminCompanyService service, CompaniesResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PreAuthorize("hasRole(\'ADMIN\')")
  @GetMapping("/api/v1/identity-administration/companies")
  public PageResponse<CompanyResponse> list(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) CompanyRole companyRole,
      @RequestParam(required = false) CompanyStatus status,
      @RequestParam(required = false) VerificationStatus verificationStatus,
      @RequestParam(required = false) Industry industry,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return responseMapper.toCompanyPage(service.list(q, companyRole, status, verificationStatus, industry, page, size));
  }

  @PreAuthorize("hasRole(\'ADMIN\')")
  @GetMapping("/api/v1/identity-administration/companies/{id}")
  public CompanyResponse detail(@PathVariable UUID id) {
    return responseMapper.toCompany(service.detail(id));
  }

  @PreAuthorize("hasRole(\'ADMIN\')")
  @GetMapping("/api/v1/identity-administration/companies/{id}/verification-history")
  public ContentResponse<CompanyVerificationHistoryResponse> adminHistory(@PathVariable UUID id) {
    return responseMapper.toCompanyVerificationHistoryContent(service.adminHistory(id));
  }

  @PreAuthorize("hasRole(\'ADMIN\')")
  @PostMapping(
      "/api/v1/identity-administration/companies/{id}/{action:approve|reject|activate|deactivate}")
  public CompanyResponse decision(
      @PathVariable UUID id,
      @PathVariable String action,
      @RequestBody @Valid CompanyDecisionRequest b) {
    return responseMapper.toCompany(service.decision(id, action, b));
  }
}
