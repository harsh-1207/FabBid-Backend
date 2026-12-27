package com.fabbid.identity.companies.controller;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.companies.dto.mapper.CompaniesResponseMapper;
import com.fabbid.identity.companies.dto.request.ChangePasswordRequest;
import com.fabbid.identity.companies.dto.request.UpdateCompanyRequest;
import com.fabbid.identity.companies.dto.request.VerificationSubmitRequest;
import com.fabbid.identity.companies.dto.response.CompanyResponse;
import com.fabbid.identity.companies.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.identity.companies.dto.response.VerificationResponse;
import com.fabbid.identity.companies.service.CompanyService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class CompanyController {
  private final CompanyService service;

  private final CompaniesResponseMapper responseMapper;

  public CompanyController(CompanyService service, CompaniesResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/companies/me")
  public CompanyResponse company() {
    return responseMapper.toCompany(service.company());
  }

  @PatchMapping("/api/v1/companies/me")
  public CompanyResponse update(@RequestBody @Valid UpdateCompanyRequest b) {
    return responseMapper.toCompany(service.update(b));
  }

  @PostMapping("/api/v1/companies/me/change-password")
  public Map<String, Object> changePassword(
      @RequestBody @Valid ChangePasswordRequest b) {
    return service.changePassword(b);
  }

  @GetMapping("/api/v1/companies/me/verification")
  public VerificationResponse verification() {
    return responseMapper.toVerification(service.verification());
  }

  @GetMapping("/api/v1/companies/me/verification/history")
  public ContentResponse<CompanyVerificationHistoryResponse> history() {
    return responseMapper.toCompanyVerificationHistoryContent(service.history());
  }

  @PostMapping("/api/v1/companies/me/verification/submit")
  public CompanyResponse submit(
      @RequestBody(required = false) @Valid VerificationSubmitRequest b) {
    return responseMapper.toCompany(service.submit(b));
  }
}
