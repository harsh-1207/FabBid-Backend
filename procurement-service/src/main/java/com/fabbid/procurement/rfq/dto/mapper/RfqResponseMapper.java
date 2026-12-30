package com.fabbid.procurement.rfq.dto.mapper;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.common.dto.response.PageResponse;
import com.fabbid.procurement.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqDocumentResponse;
import com.fabbid.procurement.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.procurement.rfq.dto.response.RfqItemResponse;
import com.fabbid.procurement.rfq.dto.response.RfqResponse;
import com.fabbid.procurement.rfq.dto.response.RfqStatusHistoryResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class RfqResponseMapper {
  private final ObjectMapper mapper;

  public RfqResponseMapper(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public ContentResponse<RfqDocumentResponse> toRfqDocumentContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, RfqDocumentResponse.class));
  }

  public ContentResponse<RfqItemDetailsResponse> toRfqItemDetailsContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, RfqItemDetailsResponse.class));
  }

  public ContentResponse<RfqStatusHistoryResponse> toRfqStatusHistoryContent(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(ContentResponse.class, RfqStatusHistoryResponse.class));
  }

  public PageResponse<RfqResponse> toRfqPage(Map<String, Object> payload) {
    return mapper.convertValue(payload, mapper.getTypeFactory().constructParametricType(PageResponse.class, RfqResponse.class));
  }

  public RfqDetailsResponse toRfqDetails(Map<String, Object> payload) {
    return mapper.convertValue(payload, RfqDetailsResponse.class);
  }

  public RfqDocumentResponse toRfqDocument(Map<String, Object> payload) {
    return mapper.convertValue(payload, RfqDocumentResponse.class);
  }

  public RfqItemResponse toRfqItem(Map<String, Object> payload) {
    return mapper.convertValue(payload, RfqItemResponse.class);
  }

  public RfqResponse toRfq(Map<String, Object> payload) {
    return mapper.convertValue(payload, RfqResponse.class);
  }
}
