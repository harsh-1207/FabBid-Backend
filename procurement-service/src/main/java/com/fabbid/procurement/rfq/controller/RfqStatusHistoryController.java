package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.procurement.rfq.service.RfqStatusHistoryService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class RfqStatusHistoryController {
  private final RfqStatusHistoryService service;
  private final RfqResponseMapper responseMapper;

  public RfqStatusHistoryController(
      RfqStatusHistoryService service, RfqResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/rfqs/{id}/status-history")
  public ContentResponse<RfqStatusHistoryResponse> history(@PathVariable UUID id) {
    return responseMapper.toRfqStatusHistoryContent(service.history(id));
  }
}
