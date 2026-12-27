package com.fabbid.procurement.quotation.dto.mapper;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.quotation.dto.response.QuotationDetailsResponse;
import com.fabbid.procurement.quotation.dto.response.QuotationLineResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class QuotationResponseMapper {
  private final ObjectMapper mapper;

  public QuotationResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public ContentResponse<QuotationLineResponse> toQuotationLineContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, QuotationLineResponse.class));
  }

  public PageResponse<QuotationDetailsResponse> toQuotationDetailsPage(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(PageResponse.class, QuotationDetailsResponse.class));
  }

  public QuotationDetailsResponse toQuotationDetails(Map<String, Object> payload) {
    return mapper.convertValue(payload, QuotationDetailsResponse.class);
  }
}
