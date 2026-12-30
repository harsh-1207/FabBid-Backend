package com.fabbid.auction.lifecycle.controller;

import com.fabbid.auction.common.dto.response.ContentResponse;
import com.fabbid.auction.lifecycle.dto.mapper.LifecycleResponseMapper;
import com.fabbid.auction.lifecycle.dto.response.AuctionStatusHistoryResponse;
import com.fabbid.auction.lifecycle.service.AuctionStatusHistoryService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuctionStatusHistoryController {
  private final AuctionStatusHistoryService service;
  private final LifecycleResponseMapper responseMapper;

  public AuctionStatusHistoryController(
      AuctionStatusHistoryService service, LifecycleResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/auctions/{id}/status-history")
  public ContentResponse<AuctionStatusHistoryResponse> history(@PathVariable UUID id) {
    return responseMapper.toAuctionStatusHistoryContent(service.history(id));
  }
}
