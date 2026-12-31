package com.fabbid.order.fulfillment.controller;

import com.fabbid.order.fulfillment.service.impl.PaymentService;
import java.util.*;
import java.io.IOException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fabbid.order.common.exception.ApiException;
import com.fabbid.order.common.exception.GlobalExceptionHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Controller contract tests. Business rules are tested separately in service tests. */
class PaymentControllerTest {
  private final PaymentService payments = mock(PaymentService.class);
  private final PaymentController controller = new PaymentController(payments);
  @Nested class PositiveTests {
    @Test void purchaseOrder_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      ResponseEntity<byte[]> expected = ResponseEntity.ok(new byte[]{37,80,68,70,45});
      when(payments.purchaseOrder(id)).thenReturn(expected);
      assertSame(expected, controller.purchaseOrder(id));
      verify(payments).purchaseOrder(id);
    }

    @Test void details_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      Map<String, Object> expected = Map.of("result", "test-result");
      when(payments.details(id)).thenReturn(expected);
      assertSame(expected, controller.details(id));
      verify(payments).details(id);
    }

    @Test void submit_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      String reference = "test-reference";
      MultipartFile file = new org.springframework.mock.web.MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{37,80,68,70,45});
      controller.submit(id, stage, reference, file);
      verify(payments).submit(id, stage, reference, file);
    }

    @Test void review_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      PaymentController.Review body = new PaymentController.Review(true, "verified");
      controller.review(id, stage, body);
      verify(payments).review(id, stage, body.verified(), body.remarks());
    }

    @Test void proof_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      ResponseEntity<byte[]> expected = ResponseEntity.ok(new byte[]{37,80,68,70,45});
      when(payments.proof(id, stage)).thenReturn(expected);
      assertSame(expected, controller.proof(id, stage));
      verify(payments).proof(id, stage);
    }

    @Test void invoice_delegatesAndReturnsResponse() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      ResponseEntity<byte[]> expected = ResponseEntity.ok(new byte[]{37,80,68,70,45});
      when(payments.invoice(id, stage)).thenReturn(expected);
      assertSame(expected, controller.invoice(id, stage));
      verify(payments).invoice(id, stage);
    }
  }
  @Nested class NegativeTests {
    @Test void purchaseOrder_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(payments.purchaseOrder(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.purchaseOrder(id)));
    }

    @Test void details_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      ApiException failure = ApiException.forbidden();
      when(payments.details(id)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.details(id)));
    }

    @Test void submit_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      String reference = "test-reference";
      MultipartFile file = new org.springframework.mock.web.MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{37,80,68,70,45});
      ApiException failure = ApiException.forbidden();
      doThrow(failure).when(payments).submit(id, stage, reference, file);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.submit(id, stage, reference, file)));
    }

    @Test void review_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      PaymentController.Review body = new PaymentController.Review(true, "verified");
      ApiException failure = ApiException.forbidden();
      doThrow(failure).when(payments).review(id, stage, body.verified(), body.remarks());
      assertSame(failure, assertThrows(ApiException.class, () -> controller.review(id, stage, body)));
    }

    @Test void proof_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      ApiException failure = ApiException.forbidden();
      when(payments.proof(id, stage)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.proof(id, stage)));
    }

    @Test void invoice_propagatesBusinessRejection() throws Exception {
      UUID id = UUID.randomUUID();
      String stage = "advance";
      ApiException failure = ApiException.forbidden();
      when(payments.invoice(id, stage)).thenThrow(failure);
      assertSame(failure, assertThrows(ApiException.class, () -> controller.invoice(id, stage)));
    }
  }
  @Nested class EdgeTests {
    @Test void purchaseOrder_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/payments/purchase-order")).andExpect(status().isBadRequest());
      verifyNoInteractions(payments);
    }

    @Test void details_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/payments")).andExpect(status().isBadRequest());
      verifyNoInteractions(payments);
    }

    @Test void submit_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.multipart("/api/v1/orders/not-a-uuid/payments/advance/proof").file(new org.springframework.mock.web.MockMultipartFile("file",new byte[]{1}))).andExpect(status().isBadRequest());
      verifyNoInteractions(payments);
    }

    @Test void review_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.POST, "/api/v1/orders/not-a-uuid/payments/advance/review")).andExpect(status().isBadRequest());
      verifyNoInteractions(payments);
    }

    @Test void proof_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/payments/advance/proof")).andExpect(status().isBadRequest());
      verifyNoInteractions(payments);
    }

    @Test void invoice_rejectsMalformedUuid() throws Exception {
      MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
      mvc.perform(MockMvcRequestBuilders.request(HttpMethod.GET, "/api/v1/orders/not-a-uuid/payments/advance/invoice")).andExpect(status().isBadRequest());
      verifyNoInteractions(payments);
    }
  }
}
