package com.fabbid.procurement.quotation.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.quotation.dto.mapper.QuotationResponseMapper;
import com.fabbid.procurement.quotation.dto.response.QuotationLineResponse;
import com.fabbid.procurement.quotation.service.QuotationItemService;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class QuotationItemControllerTest {
  private final QuotationItemService service = mock(QuotationItemService.class);
  private final QuotationResponseMapper responseMapper = mock(QuotationResponseMapper.class);
  private final QuotationItemController controller = new QuotationItemController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void items_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<QuotationLineResponse> expected = mock(ContentResponse.class);
      when(service.items(id)).thenReturn(payload);
      when(responseMapper.toQuotationLineContent(payload)).thenReturn(expected);
      assertSame(expected, controller.items(id));
      verify(responseMapper).toQuotationLineContent(payload);
      verify(service).items(id);
    }
  }
  @Nested class NegativeTests {
    @Test void items_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.items(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.items(id)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void items_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/quotations/not-a-uuid/items")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
