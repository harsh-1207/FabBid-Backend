package com.fabbid.admin.quotation.feign;

import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.quotation.dto.request.ChangeQuotationStatusRequest;
import com.fabbid.admin.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.admin.quotation.enums.QuotationStatus;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "procurement-service",
    contextId = "adminQuotationClient",
    url = "${fabbid.gateway}")
public interface QuotationClient {
  @GetMapping("/api/v1/procurement-administration/quotations")
  PageResponse<QuotationDetailsResponse> quotationAdminList(
      @RequestParam(value = "rfqId", required = false) UUID rfqId,
      @RequestParam(value = "status", required = false) QuotationStatus status,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size);

  @GetMapping("/api/v1/procurement-administration/quotations/{id}")
  QuotationDetailsResponse quotationAdminDetail(@PathVariable("id") UUID id);

  @PatchMapping("/api/v1/procurement-administration/quotations/{id}/status")
  QuotationDetailsResponse quotationAdminChangeStatus(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ChangeQuotationStatusRequest request);
}
