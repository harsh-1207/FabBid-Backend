package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.rfq.dto.request.AuctionSyncRequest;
import com.fabbid.procurement.rfq.service.ProcurementInternalService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;

@RestController
public class ProcurementInternalController {
  private final ProcurementInternalService service;

  public ProcurementInternalController(ProcurementInternalService service) {
    this.service = service;
  }

  @GetMapping("/internal/v1/procurement/rfqs/{id}/snapshot")
  @Hidden
  public Map<String, Object> snapshot(@PathVariable UUID id) {
    return service.snapshot(id);
  }

  @GetMapping("/internal/v1/procurement/rfqs/{id}/quotes")
  @Hidden
  public Map<String, Object> snapshotQuotes(@PathVariable UUID id) {
    return service.snapshotQuotes(id);
  }

  @PostMapping("/internal/v1/procurement/rfqs/{id}/{action:open|cancel|freeze|award}")
  @Hidden
  public Map<String, Object> sync(
      @PathVariable UUID id,
      @PathVariable String action,
      @RequestBody @Valid AuctionSyncRequest b) {
    return service.sync(id, action, b);
  }
}
