package com.fabbid.identity.documents.controller;

import com.fabbid.identity.common.dto.response.ContentResponse;
import com.fabbid.identity.documents.dto.mapper.DocumentsResponseMapper;
import com.fabbid.identity.documents.dto.request.DocumentReviewRequest;
import com.fabbid.identity.documents.dto.response.CompanyDocumentResponse;
import com.fabbid.identity.documents.service.AdminDocumentService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class AdminDocumentControllerTest {
  private final AdminDocumentService service = mock(AdminDocumentService.class);
  private final DocumentsResponseMapper responseMapper = mock(DocumentsResponseMapper.class);
  private final AdminDocumentController controller = new AdminDocumentController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void adminDocs_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<CompanyDocumentResponse> expected = mock(ContentResponse.class);
      when(service.adminDocs(id)).thenReturn(payload);
      when(responseMapper.toCompanyDocumentContent(payload)).thenReturn(expected);
      assertSame(expected, controller.adminDocs(id));
      verify(responseMapper).toCompanyDocumentContent(payload);
      verify(service).adminDocs(id);
    }

    @Test void adminDownload_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      ResponseEntity<Resource> expected = ResponseEntity.ok(new org.springframework.core.io.ByteArrayResource(new byte[]{1,2,3}));
      when(service.adminDownload(id, docId)).thenReturn(expected);
      assertSame(expected, controller.adminDownload(id, docId));
      verify(service).adminDownload(id, docId);
    }

    @Test void review_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      DocumentReviewRequest b = mock(DocumentReviewRequest.class);
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyDocumentResponse expected = mock(CompanyDocumentResponse.class);
      when(service.review(id, docId, b)).thenReturn(payload);
      when(responseMapper.toCompanyDocument(payload)).thenReturn(expected);
      assertSame(expected, controller.review(id, docId, b));
      verify(responseMapper).toCompanyDocument(payload);
      verify(service).review(id, docId, b);
    }
  }
  @Nested class NegativeTests {
    @Test void adminDocs_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.adminDocs(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.adminDocs(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void adminDownload_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.adminDownload(id, docId)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.adminDownload(id, docId)));
    }

    @Test void review_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      DocumentReviewRequest b = mock(DocumentReviewRequest.class);
      ApiException failure = ApiException.forbidden();
      when(service.review(id, docId, b)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.review(id, docId, b)));
      verifyNoInteractions(responseMapper);
    }
  }
  @Nested class EdgeTests {
    @Test void adminDocs_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/identity-administration/companies/not-a-uuid/documents")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void adminDownload_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/identity-administration/companies/not-a-uuid/documents/not-a-uuid/download")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void review_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/identity-administration/companies/not-a-uuid/documents/not-a-uuid/review")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
