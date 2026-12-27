package com.fabbid.admin.dashboard.controller;

import com.fabbid.admin.dashboard.dto.response.DashboardResponse;
import com.fabbid.admin.dashboard.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardController {
  private final DashboardService service;

  public DashboardController(DashboardService service) {
    this.service = service;
  }

  @GetMapping
  public DashboardResponse dashboard() {
    return service.dashboard();
  }
}
