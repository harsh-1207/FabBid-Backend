package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqResponse;
import com.fabbid.procurement.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import com.fabbid.procurement.rfq.service.AdminRfqService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/procurement-administration/rfqs")
public class AdminRfqController {
  private final AdminRfqService service;
  private final RfqResponseMapper responseMapper;

  public AdminRfqController(AdminRfqService service, RfqResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("")
  public PageResponse<RfqResponse> list(
      @RequestParam(value = "status", required = false) RfqStatus status,
      @RequestParam(value = "industry", required = false) Industry industry,
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return responseMapper.toRfqPage(service.list(status, industry, q, page, size));
  }

  @GetMapping("/{id}")
  public RfqDetailsResponse detail(@PathVariable("id") UUID id) {
    return responseMapper.toRfqDetails(service.detail(id));
  }

  @GetMapping("/{id}/items")
  public ContentResponse<RfqItemDetailsResponse> items(@PathVariable("id") UUID id) {
    return responseMapper.toRfqItemDetailsContent(service.items(id));
  }

  @GetMapping("/{id}/status-history")
  public ContentResponse<RfqStatusHistoryResponse> history(@PathVariable("id") UUID id) {
    return responseMapper.toRfqStatusHistoryContent(service.history(id));
  }

  @PutMapping("/{id}")
  public RfqDetailsResponse update(
      @PathVariable("id") UUID id, @RequestBody @Valid RfqRequest request) {
    return responseMapper.toRfqDetails(service.update(id, request));
  }

  @PatchMapping("/{id}/status")
  public RfqDetailsResponse changeStatus(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ChangeRfqStatusRequest request) {
    return responseMapper.toRfqDetails(service.changeStatus(id, request));
  }
}
