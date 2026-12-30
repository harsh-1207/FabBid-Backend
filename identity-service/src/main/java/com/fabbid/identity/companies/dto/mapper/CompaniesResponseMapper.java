package com.fabbid.identity.companies.dto.mapper;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.common.dto.response.PageResponse;
import com.fabbid.identity.companies.dto.response.CompanyResponse;
import com.fabbid.identity.companies.dto.response.CompanyVerificationHistoryResponse;
import com.fabbid.identity.companies.dto.response.VerificationResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CompaniesResponseMapper {
  private final ObjectMapper mapper;

  public CompaniesResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public ContentResponse<CompanyVerificationHistoryResponse> toCompanyVerificationHistoryContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, CompanyVerificationHistoryResponse.class));
  }

  public PageResponse<CompanyResponse> toCompanyPage(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(PageResponse.class, CompanyResponse.class));
  }

  public CompanyResponse toCompany(Map<String, Object> payload) {
    return mapper.convertValue(payload, CompanyResponse.class);
  }

  public VerificationResponse toVerification(Map<String, Object> payload) {
    return mapper.convertValue(payload, VerificationResponse.class);
  }
}
