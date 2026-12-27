package com.fabbid.procurement.quotation.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.quotation.dto.mapper.QuotationResponseMapper;
import com.fabbid.procurement.quotation.dto.response.QuotationLineResponse;
import com.fabbid.procurement.quotation.service.QuotationItemService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class QuotationItemController {
  private final QuotationItemService service;
  private final QuotationResponseMapper responseMapper;

  public QuotationItemController(QuotationItemService service, QuotationResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/quotations/{id}/items")
  public ContentResponse<QuotationLineResponse> items(@PathVariable UUID id) {
    return responseMapper.toQuotationLineContent(service.items(id));
  }
}
