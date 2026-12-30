package com.fabbid.order.fulfillment.controller;

import com.fabbid.order.fulfillment.dto.mapper.FulfillmentResponseMapper;
import com.fabbid.order.fulfillment.dto.request.FeedbackRequest;
import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import com.fabbid.order.fulfillment.dto.response.FeedbackEligibilityResponse;
import com.fabbid.order.fulfillment.dto.response.FeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierFeedbackResponse;
import com.fabbid.order.fulfillment.dto.response.SupplierRatingResponse;
import com.fabbid.order.fulfillment.service.SupplierFeedbackService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class SupplierFeedbackController {
  private final SupplierFeedbackService service;

  private final FulfillmentResponseMapper responseMapper;

  public SupplierFeedbackController(
      SupplierFeedbackService service, FulfillmentResponseMapper responseMapper) {
    this.responseMapper = responseMapper;
    this.service = service;
  }

  @GetMapping("/api/v1/orders/{id}/feedback/eligibility")
  public FeedbackEligibilityResponse feedbackEligibility(@PathVariable UUID id) {
    return responseMapper.toFeedbackEligibility(service.feedbackEligibility(id));
  }

  @GetMapping("/api/v1/orders/{id}/feedback")
  public FeedbackResponse getFeedback(@PathVariable UUID id) {
    return responseMapper.toFeedback(service.getFeedback(id));
  }

  @RequestMapping(
      value = "/api/v1/orders/{id}/feedback",
      method = {RequestMethod.POST, RequestMethod.PUT})
  public SupplierFeedbackResponse rate(
      @PathVariable UUID id, @RequestBody @Valid FeedbackRequest b) {
    return responseMapper.toSupplierFeedback(service.rate(id, b));
  }

  @GetMapping("/api/v1/orders/{id}/supplier-rating")
  public SupplierRatingResponse supplierRating(@PathVariable UUID id) {
    return responseMapper.toSupplierRating(service.supplierRating(id));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping("/api/v1/orders/{id}/feedback/moderate")
  public SupplierFeedbackResponse moderate(
      @PathVariable UUID id, @RequestBody @Valid ModerateFeedbackRequest b) {
    return responseMapper.toSupplierFeedback(service.moderate(id, b));
  }
}
