package com.fabbid.identity.documents.dto.mapper;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.documents.dto.response.CompanyDocumentResponse;
import com.fabbid.identity.documents.dto.response.DocumentsResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DocumentsResponseMapper {
  private final ObjectMapper mapper;

  public DocumentsResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public ContentResponse<CompanyDocumentResponse> toCompanyDocumentContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, CompanyDocumentResponse.class));
  }

  public CompanyDocumentResponse toCompanyDocument(Map<String, Object> payload) {
    return mapper.convertValue(payload, CompanyDocumentResponse.class);
  }

  public DocumentsResponse toDocuments(Map<String, Object> payload) {
    return mapper.convertValue(payload, DocumentsResponse.class);
  }
}
