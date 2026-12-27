package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.request.CancelRfqRequest;
import com.fabbid.procurement.rfq.dto.request.PublishRfqRequest;
import com.fabbid.procurement.rfq.dto.request.RfqDeadlineRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqResponse;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import com.fabbid.procurement.rfq.service.RfqService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class RfqController {
  private final RfqService service;
  private final RfqResponseMapper responseMapper;

  public RfqController(RfqService service, RfqResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @PreAuthorize("hasRole('BUYER')")
  @PostMapping("/api/v1/rfqs")
  @ResponseStatus(HttpStatus.CREATED)
  public RfqDetailsResponse create(@RequestBody @Valid RfqRequest b) {
    return responseMapper.toRfqDetails(service.create(b));
  }

  @GetMapping("/api/v1/rfqs")
  public PageResponse<RfqResponse> list(
      @RequestParam(required = false) RfqStatus status,
      @RequestParam(required = false) Industry industry,
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return responseMapper.toRfqPage(service.list(status, industry, q, page, size));
  }

  @GetMapping("/api/v1/rfqs/{id}")
  public RfqDetailsResponse get(@PathVariable UUID id) {
    return responseMapper.toRfqDetails(service.get(id));
  }

  @PreAuthorize("hasRole('BUYER')")
  @PutMapping("/api/v1/rfqs/{id}")
  public RfqDetailsResponse update(
      @PathVariable UUID id, @RequestBody @Valid RfqRequest b) {
    return responseMapper.toRfqDetails(service.update(id, b));
  }

  @PreAuthorize("hasRole('BUYER')")
  @PatchMapping("/api/v1/rfqs/{id}/deadline")
  public RfqDetailsResponse updateDeadline(
      @PathVariable UUID id, @RequestBody @Valid RfqDeadlineRequest b) {
    return responseMapper.toRfqDetails(service.updateDeadline(id, b));
  }

  @PreAuthorize("hasRole('BUYER')")
  @PostMapping("/api/v1/rfqs/{id}/publish")
  public RfqDetailsResponse publish(
      @PathVariable UUID id,
      @RequestBody(required = false) @Valid PublishRfqRequest b) {
    return responseMapper.toRfqDetails(service.publish(id, b));
  }

  @PreAuthorize("hasRole('BUYER')")
  @PostMapping("/api/v1/rfqs/{id}/cancel")
  public RfqResponse cancel(
      @PathVariable UUID id, @RequestBody @Valid CancelRfqRequest b) {
    return responseMapper.toRfq(service.cancel(id, b));
  }
}
