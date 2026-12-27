package com.fabbid.procurement.quotation.controller;

import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.quotation.dto.mapper.QuotationResponseMapper;
import com.fabbid.procurement.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.procurement.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import com.fabbid.procurement.quotation.service.AdminQuotationService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/procurement-administration/quotations")
public class AdminQuotationController {
  private final AdminQuotationService service;
  private final QuotationResponseMapper responseMapper;

  public AdminQuotationController(AdminQuotationService service, QuotationResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<QuotationDetailsResponse> list(
      @RequestParam(value = "rfqId", required = false) UUID rfqId,
      @RequestParam(value = "status", required = false) QuotationStatus status,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return responseMapper.toQuotationDetailsPage(service.list(rfqId, status, page, size));
  }

  @GetMapping("/{id}")
  public QuotationDetailsResponse detail(@PathVariable("id") UUID id) {
    return responseMapper.toQuotationDetails(service.detail(id));
  }

  @PatchMapping("/{id}/status")
  public QuotationDetailsResponse changeStatus(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ChangeQuotationStatusRequest request) {
    return responseMapper.toQuotationDetails(service.changeStatus(id, request));
  }
}
