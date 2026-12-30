package com.fabbid.identity.auth.service;

import com.fabbid.identity.auth.dto.request.LoginRequest;
import com.fabbid.identity.auth.dto.request.RegisterRequest;
import com.fabbid.identity.auth.dto.response.LoginResponse;
import com.fabbid.identity.auth.dto.response.RegistrationResponse;
import com.fabbid.identity.companies.dto.response.CompanySummaryResponse;
import java.util.*;

public interface AuthService {
  RegistrationResponse register(RegisterRequest request);

  LoginResponse login(LoginRequest request);

  LoginResponse refresh(String token);
  Map<String,Object> revoke(String token);
  CompanySummaryResponse me();

  Map<String, Object> logout();
}
