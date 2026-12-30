package com.fabbid.admin.rfq.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.admin.rfq.dto.request.RfqRequest;
import com.fabbid.admin.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqResponse;
import com.fabbid.admin.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.admin.rfq.enums.RfqStatus;
import com.fabbid.admin.rfq.service.RfqAdminService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/admin/rfqs")
public class RfqAdminController {
  private final RfqAdminService service;

  public RfqAdminController(RfqAdminService service) {
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<RfqResponse> list(
      @RequestParam(value = "status", required = false) RfqStatus status,
      @RequestParam(value = "industry", required = false) Industry industry,
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return service.list(status, industry, q, page, size);
  }

  @GetMapping("/{id}")
  public RfqDetailsResponse detail(@PathVariable("id") UUID id) {
    return service.detail(id);
  }

  @GetMapping("/{id}/items")
  public ContentResponse<RfqItemDetailsResponse> items(@PathVariable("id") UUID id) {
    return service.items(id);
  }

  @GetMapping("/{id}/status-history")
  public ContentResponse<RfqStatusHistoryResponse> history(@PathVariable("id") UUID id) {
    return service.history(id);
  }

  @PutMapping("/{id}")
  public RfqDetailsResponse update(
      @PathVariable("id") UUID id, @RequestBody @Valid RfqRequest request) {
    return service.update(id, request);
  }

  @PatchMapping("/{id}/status")
  public RfqDetailsResponse changeStatus(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ChangeRfqStatusRequest request) {
    return service.changeStatus(id, request);
  }
}
