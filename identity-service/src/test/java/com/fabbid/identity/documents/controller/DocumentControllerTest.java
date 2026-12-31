package com.fabbid.identity.documents.controller;

import com.fabbid.identity.documents.dto.mapper.DocumentsResponseMapper;
import com.fabbid.identity.documents.dto.response.CompanyDocumentResponse;
import com.fabbid.identity.documents.dto.response.DocumentsResponse;
import com.fabbid.identity.documents.enums.CompanyDocumentType;
import com.fabbid.identity.documents.service.DocumentService;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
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
class DocumentControllerTest {
  private final DocumentService service = mock(DocumentService.class);
  private final DocumentsResponseMapper responseMapper = mock(DocumentsResponseMapper.class);
  private final DocumentController controller = new DocumentController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void documents_delegatesAndReturnsResponse() throws Exception {
      Map<String, Object> payload = Map.of("result", "test-result");
      DocumentsResponse expected = mock(DocumentsResponse.class);
      when(service.documents()).thenReturn(payload);
      when(responseMapper.toDocuments(payload)).thenReturn(expected);
      assertSame(expected, controller.documents());
      verify(responseMapper).toDocuments(payload);
      verify(service).documents();
    }

    @Test void upload_delegatesAndReturnsResponse() throws Exception {
      CompanyDocumentType documentType = CompanyDocumentType.values()[0];
      MultipartFile file = new org.springframework.mock.web.MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{37,80,68,70,45});
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyDocumentResponse expected = mock(CompanyDocumentResponse.class);
      when(service.upload(documentType, file)).thenReturn(payload);
      when(responseMapper.toCompanyDocument(payload)).thenReturn(expected);
      assertSame(expected, controller.upload(documentType, file));
      verify(responseMapper).toCompanyDocument(payload);
      verify(service).upload(documentType, file);
    }

    @Test void document_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      CompanyDocumentResponse expected = mock(CompanyDocumentResponse.class);
      when(service.document(id)).thenReturn(payload);
      when(responseMapper.toCompanyDocument(payload)).thenReturn(expected);
      assertSame(expected, controller.document(id));
      verify(responseMapper).toCompanyDocument(payload);
      verify(service).document(id);
    }

    @Test void download_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ResponseEntity<Resource> expected = ResponseEntity.ok(new org.springframework.core.io.ByteArrayResource(new byte[]{1,2,3}));
      when(service.download(id)).thenReturn(expected);
      assertSame(expected, controller.download(id));
      verify(service).download(id);
    }
  }
  @Nested class NegativeTests {
    @Test void documents_propagatesBusinessRejection() throws Exception {
      ApiException failure = ApiException.forbidden();
      when(service.documents()).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.documents()));
      verifyNoInteractions(responseMapper);
    }

    @Test void upload_propagatesBusinessRejection() throws Exception {
      CompanyDocumentType documentType = CompanyDocumentType.values()[0];
      MultipartFile file = new org.springframework.mock.web.MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{37,80,68,70,45});
      ApiException failure = ApiException.forbidden();
      when(service.upload(documentType, file)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.upload(documentType, file)));
      verifyNoInteractions(responseMapper);
    }

    @Test void document_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.document(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.document(id)));
      verifyNoInteractions(responseMapper);
    }

    @Test void download_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.download(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.download(id)));
    }
  }
  @Nested class EdgeTests {
    @Test void upload_rejectsMalformedQuery() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.multipart("/api/v1/companies/me/documents").file(new org.springframework.mock.web.MockMultipartFile("file",new byte[]{1})).param("documentType", "invalid-value")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void document_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/companies/me/documents/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void download_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/companies/me/documents/not-a-uuid/download")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
