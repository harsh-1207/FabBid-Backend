package com.fabbid.procurement.quotation.controller;

import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.quotation.dto.mapper.QuotationResponseMapper;
import com.fabbid.procurement.quotation.dto.request.QuotationActionRequest;
import com.fabbid.procurement.quotation.dto.request.QuotationRequest;
import com.fabbid.procurement.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import com.fabbid.procurement.quotation.service.QuotationService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class QuotationController {
  private final QuotationService service;

  private final QuotationResponseMapper responseMapper;

  public QuotationController(QuotationService service, QuotationResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PreAuthorize("hasRole('SUPPLIER')")
  @PostMapping("/api/v1/rfqs/{rfqId}/quotations")
  public QuotationDetailsResponse createQuote(
      @PathVariable UUID rfqId, @RequestBody @Valid QuotationRequest b) {
    return responseMapper.toQuotationDetails(service.createQuote(rfqId, b));
  }

  @GetMapping("/api/v1/quotations")
  public PageResponse<QuotationDetailsResponse> quotes(
      @RequestParam(required = false) UUID rfqId,
      @RequestParam(required = false) QuotationStatus status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return responseMapper.toQuotationDetailsPage(service.quotes(rfqId, status, page, size));
  }

  @GetMapping("/api/v1/rfqs/{rfqId}/quotations")
  public PageResponse<QuotationDetailsResponse> rfqQuotes(
      @PathVariable UUID rfqId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return responseMapper.toQuotationDetailsPage(service.rfqQuotes(rfqId, page, size));
  }

  @GetMapping("/api/v1/quotations/{id}")
  public QuotationDetailsResponse quote(@PathVariable UUID id) {
    return responseMapper.toQuotationDetails(service.quote(id));
  }

  @PutMapping("/api/v1/quotations/{id}")
  public QuotationDetailsResponse updateQuote(
      @PathVariable UUID id, @RequestBody @Valid QuotationRequest b) {
    return responseMapper.toQuotationDetails(service.updateQuote(id, b));
  }

  @PreAuthorize("hasAnyRole('BUYER','SUPPLIER')")
  @PostMapping("/api/v1/quotations/{id}/{action:submit|withdraw|reject}")
  public QuotationDetailsResponse quoteAction(
      @PathVariable UUID id,
      @PathVariable String action,
      @RequestBody(required = false) @Valid QuotationActionRequest b) {
    return responseMapper.toQuotationDetails(service.quoteAction(id, action, b));
  }

  @PreAuthorize("hasAnyRole('BUYER','SUPPLIER')")
  @GetMapping("/api/v1/quotations/{id}/auction")
  public Map<String, Object> associatedAuction(@PathVariable UUID id) {
    return service.associatedAuction(id);
  }

  @PreAuthorize("hasRole('BUYER')")
  @GetMapping("/api/v1/quotations/{id}/supplier-profile")
  public Map<String, Object> supplierProfile(@PathVariable UUID id) {
    return service.supplierProfile(id);
  }

  @GetMapping("/api/v1/quotations/{id}/supplier-rating")
  public Map<String, Object> rating(@PathVariable UUID id) {
    return service.rating(id);
  }
}
