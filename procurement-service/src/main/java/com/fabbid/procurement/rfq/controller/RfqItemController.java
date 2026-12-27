package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.request.RfqItemRequest;
import com.fabbid.procurement.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqItemResponse;
import com.fabbid.procurement.rfq.service.RfqItemService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class RfqItemController {
  private final RfqItemService service;
  private final RfqResponseMapper responseMapper;

  public RfqItemController(RfqItemService service, RfqResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/rfqs/{id}/items")
  public ContentResponse<RfqItemDetailsResponse> getItems(@PathVariable UUID id) {
    return responseMapper.toRfqItemDetailsContent(service.getItems(id));
  }

  @PostMapping("/api/v1/rfqs/{id}/items")
  public RfqItemResponse addItem(
      @PathVariable UUID id, @RequestBody @Valid RfqItemRequest b) {
    return responseMapper.toRfqItem(service.addItem(id, b));
  }

  @PutMapping("/api/v1/rfqs/{id}/items/{itemId}")
  public RfqItemResponse editItem(
      @PathVariable UUID id,
      @PathVariable UUID itemId,
      @RequestBody @Valid RfqItemRequest b) {
    return responseMapper.toRfqItem(service.editItem(id, itemId, b));
  }

  @DeleteMapping("/api/v1/rfqs/{id}/items/{itemId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteItem(@PathVariable UUID id, @PathVariable UUID itemId) {
    service.deleteItem(id, itemId);
  }
}
