package com.fabbid.order.fulfillment.service.impl;
import com.fabbid.order.common.exception.ApiException;
import com.fabbid.order.common.security.*;
import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.repository.PoItemRepository;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class PaymentServiceTest {
 private final PurchaseOrderService orders=mock(PurchaseOrderService.class);
 private final CompanyAccessPolicy access=mock(CompanyAccessPolicy.class);
 private final PaymentService service=new PaymentService(orders,access,mock(PoItemRepository.class));
 private final PurchaseOrder po=new PurchaseOrder();
 private final UUID id=po.id;
 private Actor actor(String role){Actor a=new Actor("COMPANY",UUID.randomUUID(),role,null,null,Long.MAX_VALUE);SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(a,null,List.of()));when(orders.own(id,a,true)).thenReturn(po);return a;}
 @BeforeEach void setup(){TransactionSynchronizationManager.initSynchronization();po.buyerCompanyId=UUID.randomUUID();po.supplierCompanyId=UUID.randomUUID();po.poNumber="PO-TEST";po.totalValue=new BigDecimal("100.01");po.currencyCode="INR";po.orderStatus=OrderStatus.ORDER_ACCEPTED;po.advanceInvoiceGeneratedAt=OffsetDateTime.now();actor("BUYER");}
 @AfterEach void clear(){if(TransactionSynchronizationManager.isSynchronizationActive())TransactionSynchronizationManager.clearSynchronization();SecurityContextHolder.clearContext();}
 private MockMultipartFile proof(){return new MockMultipartFile("file","receipt.pdf","application/pdf","%PDF-1.4".getBytes(java.nio.charset.StandardCharsets.US_ASCII));}
 @Test void submitThenVerify() throws Exception{service.submit(id,"advance","UTR123",proof());assertEquals("SUBMITTED",po.advancePaymentStatus);assertNotNull(po.advancePaymentSubmittedAt);actor("SUPPLIER");service.review(id,"advance",true,null);assertEquals("VERIFIED",po.advancePaymentStatus);assertNotNull(po.advancePaymentVerifiedAt);verify(access,never()).notify(any(),anyString(),anyString(),anyString(),any());TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);verify(access).notify(eq(po.supplierCompanyId),eq("Advance payment proof submitted"),anyString(),eq("ORDER"),eq(id));verify(access).notify(eq(po.buyerCompanyId),eq("Advance payment proof verified"),anyString(),eq("ORDER"),eq(id));}
 @Test void noBalanceBeforeDispatchReady(){assertThrows(ApiException.class,()->service.submit(id,"balance","UTR",proof()));}
 @Test void rejectedProofCanBeReplaced() throws Exception{service.submit(id,"advance","UTR",proof());actor("SUPPLIER");assertThrows(ApiException.class,()->service.review(id,"advance",false," "));service.review(id,"advance",false,"Incorrect amount");actor("BUYER");service.submit(id,"advance","UTR2",proof());assertNull(po.advancePaymentRejectionReason);assertEquals("UTR2",po.advancePaymentReference);}
 @Test void verifiedProofImmutable(){po.advancePaymentStatus="VERIFIED";assertThrows(ApiException.class,()->service.submit(id,"advance","UTR",proof()));}
 @Test void invalidFileRejected(){assertThrows(ApiException.class,()->service.submit(id,"advance","UTR",new MockMultipartFile("file","fake.pdf","application/pdf",new byte[]{1,2,3})));}
}
