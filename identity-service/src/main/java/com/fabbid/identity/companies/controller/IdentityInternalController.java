package com.fabbid.identity.companies.controller;

import com.fabbid.identity.companies.enums.Industry;
import com.fabbid.identity.companies.service.IdentityInternalService;
import com.fabbid.identity.notifications.dto.request.NotificationRequest;
import com.fabbid.identity.notifications.service.NotificationService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class IdentityInternalController {
  private final IdentityInternalService service;
  private final NotificationService secondaryService;

  public IdentityInternalController(
      IdentityInternalService service, NotificationService secondaryService) {
    this.service = service;
    this.secondaryService = secondaryService;
  }

  @GetMapping("/internal/v1/identity/companies/{id}/eligibility")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> eligibility(@PathVariable UUID id) {
    return service.eligibility(id);
  }

  @GetMapping("/internal/v1/identity/companies/{id}/supplier-profile")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> supplierProfile(@PathVariable UUID id) {
    return service.supplierProfile(id);
  }

  @GetMapping("/internal/v1/identity/matching-suppliers")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> matching(@RequestParam Industry industry) {
    return service.matching(industry);
  }

  @PostMapping("/internal/v1/identity/notifications")
  @io.swagger.v3.oas.annotations.Hidden
  public Map<String, Object> internalNotice(
      @RequestBody @Valid NotificationRequest b) {
    return secondaryService.internalNotice(b);
  }
}
