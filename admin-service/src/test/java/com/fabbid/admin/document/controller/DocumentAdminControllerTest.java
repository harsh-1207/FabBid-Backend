package com.fabbid.admin.document.controller;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.document.dto.request.DocumentReviewRequest;
import com.fabbid.admin.document.dto.response.CompanyDocumentResponse;
import com.fabbid.admin.document.service.DocumentAdminService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.admin.common.exception.ApiException;
import com.fabbid.admin.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class DocumentAdminControllerTest {
  private final DocumentAdminService service = mock(DocumentAdminService.class);
  private final DocumentAdminController controller = new DocumentAdminController(service);
  @Nested class PositiveTests {
    @Test void documents_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ContentResponse<CompanyDocumentResponse> expected = mock(ContentResponse.class);
      when(service.documents(id)).thenReturn(expected);
      assertSame(expected, controller.documents(id));
      verify(service).documents(id);
    }

    @Test void download_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      ResponseEntity<byte[]> expected = ResponseEntity.ok(new byte[]{37,80,68,70,45});
      when(service.download(id, docId)).thenReturn(expected);
      assertSame(expected, controller.download(id, docId));
      verify(service).download(id, docId);
    }

    @Test void review_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      DocumentReviewRequest request = mock(DocumentReviewRequest.class);
      CompanyDocumentResponse expected = mock(CompanyDocumentResponse.class);
      when(service.review(id, docId, request)).thenReturn(expected);
      assertSame(expected, controller.review(id, docId, request));
      verify(service).review(id, docId, request);
    }
  }
  @Nested class NegativeTests {
    @Test void documents_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.documents(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.documents(id)));
    }

    @Test void download_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.download(id, docId)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.download(id, docId)));
    }

    @Test void review_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      DocumentReviewRequest request = mock(DocumentReviewRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.review(id, docId, request)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.review(id, docId, request)));
    }
  }
  @Nested class EdgeTests {
    @Test void documents_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/companies/not-a-uuid/documents")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void download_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/admin/companies/not-a-uuid/documents/not-a-uuid/download")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }

    @Test void review_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/admin/companies/not-a-uuid/documents/not-a-uuid/review")).andExpect(status().isBadRequest());
      verifyNoInteractions(service);
    }
  }
}
