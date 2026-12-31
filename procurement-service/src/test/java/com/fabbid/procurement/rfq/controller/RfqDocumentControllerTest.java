package com.fabbid.procurement.rfq.controller;

import com.fabbid.procurement.common.dto.response.ContentResponse;
import com.fabbid.procurement.rfq.dto.mapper.RfqResponseMapper;
import com.fabbid.procurement.rfq.dto.response.RfqDocumentResponse;
import com.fabbid.procurement.rfq.enums.RfqDocumentType;
import com.fabbid.procurement.rfq.service.RfqDocumentService;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class RfqDocumentControllerTest {
  private final RfqDocumentService service = mock(RfqDocumentService.class);
  private final RfqResponseMapper responseMapper = mock(RfqResponseMapper.class);
  private final RfqDocumentController controller = new RfqDocumentController(service, responseMapper);
  @Nested class PositiveTests {
    @Test void upload_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      RfqDocumentType documentType = RfqDocumentType.values()[0];
      MultipartFile file = new org.springframework.mock.web.MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{37,80,68,70,45});
      Map<String, Object> payload = Map.of("result", "test-result");
      RfqDocumentResponse expected = mock(RfqDocumentResponse.class);
      when(service.upload(id, itemId, documentType, file)).thenReturn(payload);
      when(responseMapper.toRfqDocument(payload)).thenReturn(expected);
      assertSame(expected, controller.upload(id, itemId, documentType, file));
      verify(responseMapper).toRfqDocument(payload);
      verify(service).upload(id, itemId, documentType, file);
    }

    @Test void getDocs_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      Map<String, Object> payload = Map.of("result", "test-result");
      ContentResponse<RfqDocumentResponse> expected = mock(ContentResponse.class);
      when(service.getDocs(id, itemId)).thenReturn(payload);
      when(responseMapper.toRfqDocumentContent(payload)).thenReturn(expected);
      assertSame(expected, controller.getDocs(id, itemId));
      verify(responseMapper).toRfqDocumentContent(payload);
      verify(service).getDocs(id, itemId);
    }

    @Test void download_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      ResponseEntity<Resource> expected = ResponseEntity.ok(new org.springframework.core.io.ByteArrayResource(new byte[]{1,2,3}));
      when(service.download(id, itemId, docId)).thenReturn(expected);
      assertSame(expected, controller.download(id, itemId, docId));
      verify(service).download(id, itemId, docId);
    }

    @Test void deleteDoc_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      controller.deleteDoc(id, itemId, docId);
      verify(service).deleteDoc(id, itemId, docId);
    }
  }
  @Nested class NegativeTests {
    @Test void upload_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      RfqDocumentType documentType = RfqDocumentType.values()[0];
      MultipartFile file = new org.springframework.mock.web.MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{37,80,68,70,45});
      ApiException failure = ApiException.forbidden();
      when(service.upload(id, itemId, documentType, file)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.upload(id, itemId, documentType, file)));
      verifyNoInteractions(responseMapper);
    }

    @Test void getDocs_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.getDocs(id, itemId)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.getDocs(id, itemId)));
      verifyNoInteractions(responseMapper);
    }

    @Test void download_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(service.download(id, itemId, docId)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.download(id, itemId, docId)));
    }

    @Test void deleteDoc_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      UUID itemId = UUID.randomUUID();
      UUID docId = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      doThrow(failure).when(service).deleteDoc(id, itemId, docId);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.deleteDoc(id, itemId, docId)));
    }
  }
  @Nested class EdgeTests {
    @Test void upload_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.multipart("/api/v1/rfqs/not-a-uuid/items/not-a-uuid/documents").file(new org.springframework.mock.web.MockMultipartFile("file",new byte[]{1}))).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void getDocs_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/rfqs/not-a-uuid/items/not-a-uuid/documents")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void download_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/rfqs/not-a-uuid/items/not-a-uuid/documents/not-a-uuid/download")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }

    @Test void deleteDoc_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.DELETE, "/api/v1/rfqs/not-a-uuid/items/not-a-uuid/documents/not-a-uuid")).andExpect(status().isBadRequest());
      verifyNoInteractions(service, responseMapper);
    }
  }
}
