package com.fabbid.admin.company.feign;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.company.dto.request.CompanyDecisionRequest;
import com.fabbid.admin.company.dto.response.CompanyResponse;
import com.fabbid.admin.company.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.admin.company.enums.CompanyRole;
import com.fabbid.admin.company.enums.CompanyStatus;
import com.fabbid.admin.company.enums.VerificationStatus;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "identity-service",
    contextId = "adminIdentityClient",
    url = "${fabbid.gateway}")
public interface CompanyClient {
  @GetMapping("/internal/v1/identity/companies/{id}/eligibility")
  Map<String, Object> eligibility(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/identity-administration/companies")
  PageResponse<CompanyResponse> companyAdminCompanies(
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "companyRole", required = false) CompanyRole companyRole,
      @RequestParam(value = "status", required = false) CompanyStatus status,
      @RequestParam(value = "verificationStatus", required = false)
          VerificationStatus verificationStatus,
      @RequestParam(value = "industry", required = false) Industry industry,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size);

  @GetMapping("/api/v1/identity-administration/companies/{id}")
  CompanyResponse companyAdminCompany(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/identity-administration/companies/{id}/verification-history")
  ContentResponse<CompanyVerificationHistoryResponse> companyAdminVerificationHistory(@PathVariable("id") UUID id);

  @PostMapping("/api/v1/identity-administration/companies/{id}/{action}")
  CompanyResponse companyAdminDecision(
      @PathVariable("id") UUID id,
      @PathVariable("action") String action,
      @RequestBody @Valid CompanyDecisionRequest request);
}
