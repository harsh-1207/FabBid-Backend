package com.fabbid.admin.quotation.controller;

import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.admin.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.admin.quotation.enums.QuotationStatus;
import com.fabbid.admin.quotation.service.QuotationAdminService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/admin/quotations")
public class QuotationAdminController {
  private final QuotationAdminService service;

  public QuotationAdminController(QuotationAdminService service) {
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<QuotationDetailsResponse> list(
      @RequestParam(value = "rfqId", required = false) UUID rfqId,
      @RequestParam(value = "status", required = false) QuotationStatus status,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return service.list(rfqId, status, page, size);
  }

  @GetMapping("/{id}")
  public QuotationDetailsResponse detail(@PathVariable("id") UUID id) {
    return service.detail(id);
  }

  @PatchMapping("/{id}/status")
  public QuotationDetailsResponse changeStatus(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ChangeQuotationStatusRequest request) {
    return service.changeStatus(id, request);
  }
}
