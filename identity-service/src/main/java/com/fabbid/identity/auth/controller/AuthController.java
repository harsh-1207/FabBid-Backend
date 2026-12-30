package com.fabbid.identity.auth.controller;

import com.fabbid.identity.auth.dto.request.LoginRequest;
import com.fabbid.identity.auth.dto.request.RegisterRequest;
import com.fabbid.identity.auth.dto.response.LoginResponse;
import com.fabbid.identity.auth.dto.response.RegistrationResponse;
import com.fabbid.identity.auth.service.AuthService;
import com.fabbid.identity.companies.dto.response.CompanySummaryResponse;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
  private final AuthService service;

  public AuthController(AuthService service) {
    this.service = service;
  }

  @PostMapping("/api/v1/auth/register")
  @ResponseStatus(HttpStatus.CREATED)
  public RegistrationResponse register(@RequestBody @Valid RegisterRequest b) {
    return service.register(b);
  }

  @PostMapping("/api/v1/auth/login")
  public LoginResponse login(@RequestBody @Valid LoginRequest b) {
    return service.login(b);
  }

  public record RefreshRequest(String refreshToken) {}
  @PostMapping("/api/v1/auth/refresh") public LoginResponse refresh(@RequestBody RefreshRequest request){return service.refresh(request.refreshToken());}
  @PostMapping("/api/v1/auth/revoke") public Map<String,Object> revoke(@RequestBody RefreshRequest request){return service.revoke(request.refreshToken());}
  @GetMapping("/api/v1/auth/me")
  public CompanySummaryResponse me() {
    return service.me();
  }

  @PostMapping("/api/v1/auth/logout")
  public Map<String, Object> logout() {
    return service.logout();
  }
}
