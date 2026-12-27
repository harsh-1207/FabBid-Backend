package com.fabbid.admin.company.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.company.dto.request.CompanyDecisionRequest;
import com.fabbid.admin.company.dto.response.CompanyResponse;
import com.fabbid.admin.company.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.admin.company.enums.CompanyRole;
import com.fabbid.admin.company.enums.CompanyStatus;
import com.fabbid.admin.company.enums.VerificationStatus;
import com.fabbid.admin.company.service.CompanyAdminService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/admin/companies")
public class CompanyAdminController {
  private final CompanyAdminService service;

  public CompanyAdminController(CompanyAdminService service) {
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<CompanyResponse> companies(
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "companyRole", required = false) CompanyRole companyRole,
      @RequestParam(value = "status", required = false) CompanyStatus status,
      @RequestParam(value = "verificationStatus", required = false)
          VerificationStatus verificationStatus,
      @RequestParam(value = "industry", required = false) Industry industry,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return service.companies(q, companyRole, status, verificationStatus, industry, page, size);
  }

  @GetMapping("/{id}")
  public CompanyResponse company(@PathVariable("id") UUID id) {
    return service.company(id);
  }

  @GetMapping("/{id}/verification-history")
  public ContentResponse<CompanyVerificationHistoryResponse> verificationHistory(
      @PathVariable("id") UUID id) {
    return service.verificationHistory(id);
  }

  @PostMapping("/{id}/{action}")
  public CompanyResponse decision(
      @PathVariable("id") UUID id,
      @PathVariable("action") String action,
      @RequestBody @Valid CompanyDecisionRequest request) {
    return service.decision(id, action, request);
  }
}
