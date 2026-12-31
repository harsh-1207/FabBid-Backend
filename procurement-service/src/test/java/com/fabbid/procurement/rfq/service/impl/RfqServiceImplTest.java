package com.fabbid.procurement.rfq.service.impl;
import com.fabbid.procurement.rfq.entity.*;
import com.fabbid.procurement.rfq.enums.*;
import com.fabbid.procurement.rfq.repository.*;
import com.fabbid.procurement.quotation.repository.QuotationRepository;
import com.fabbid.procurement.common.feign.AuctionClient;
import com.fabbid.procurement.common.security.*;
import com.fabbid.procurement.common.exception.ApiException;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class RfqServiceImplTest {
 private final RfqRepository rfqs=mock(RfqRepository.class);
 private final RfqItemRepository items=mock(RfqItemRepository.class);
 private final RfqServiceImpl service=new RfqServiceImpl(mock(TransactionTemplate.class),items,rfqs,mock(CompanyAccessPolicy.class),mock(AuctionClient.class),mock(RfqDocumentRepository.class),mock(QuotationRepository.class),mock(RfqStatusHistoryRepository.class));
 private final Rfq rfq=new Rfq();
 private final RfqItem item=new RfqItem();
 private Actor actor(UUID id,String role){return new Actor("COMPANY",id,role,null,null,Long.MAX_VALUE);}
 @BeforeEach void setup(){ReflectionTestUtils.setField(service,"entityManager",mock(EntityManager.class));rfq.buyerCompanyId=UUID.randomUUID();rfq.industry=Industry.STEEL;rfq.quotationSubmittionDeadline=OffsetDateTime.now().plusDays(1);item.rfqId=rfq.id;}
 @Nested class PositiveTests {
  @Test void draftEditable(){rfq.rfqStatus=RfqStatus.DRAFT;assertDoesNotThrow(()->service.draft(rfq));}
  @Test void itemFieldsPreservePrecision(){service.itemFields(item,Map.of("itemName"," Steel ","quantity","2.125","targetUnitPrice","5.25"));assertEquals("Steel",item.itemName);assertEquals(new BigDecimal("2.125"),item.quantity);assertEquals(new BigDecimal("5.25"),item.targetUnitPrice);}
  @Test void ownerCanRead(){when(rfqs.findById(rfq.id)).thenReturn(Optional.of(rfq));assertSame(rfq,service.own(rfq.id,actor(rfq.buyerCompanyId,"BUYER"),false));}
  @Test void lockedOwnerRead(){when(rfqs.findLockedById(rfq.id)).thenReturn(Optional.of(rfq));assertSame(rfq,service.own(rfq.id,actor(rfq.buyerCompanyId,"BUYER"),true));verify(rfqs).findLockedById(rfq.id);}
  @Test void matchingSupplierCanQuote(){rfq.rfqStatus=RfqStatus.OPEN;assertDoesNotThrow(()->service.openForQuote(rfq,Map.of("industry","STEEL")));}
  @Test void budgetSumsAllLines(){item.quantity=new BigDecimal("2.000");item.targetUnitPrice=new BigDecimal("5.00");RfqItem second=new RfqItem();second.quantity=new BigDecimal("3.000");second.targetUnitPrice=new BigDecimal("6.25");when(items.findAllByRfqId(rfq.id)).thenReturn(List.of(item,second));service.recalculateBudget(rfq);assertEquals(new BigDecimal("28.75"),rfq.budgetAmount);}
 }
 @Nested class NegativeTests {
  @Test void cannotEditPublished(){rfq.rfqStatus=RfqStatus.PUBLISHED;assertThrows(ApiException.class,()->service.draft(rfq));}
  @Test void closedRfqCannotQuote(){rfq.rfqStatus=RfqStatus.CLOSED;assertThrows(ApiException.class,()->service.openForQuote(rfq,Map.of("industry","STEEL")));}
  @Test void differentIndustryCannotQuote(){rfq.rfqStatus=RfqStatus.OPEN;assertThrows(ApiException.class,()->service.openForQuote(rfq,Map.of("industry","IRON")));}
  @Test void nonOwnerCannotRead(){when(rfqs.findById(rfq.id)).thenReturn(Optional.of(rfq));assertThrows(ApiException.class,()->service.own(rfq.id,actor(UUID.randomUUID(),"BUYER"),false));}
  @Test void itemBelongingToOtherRfqHidden(){when(items.findById(item.id)).thenReturn(Optional.of(item));assertThrows(ApiException.class,()->service.item(UUID.randomUUID(),item.id));}
  @Test void zeroQuantity(){assertThrows(ApiException.class,()->service.itemFields(item,Map.of("itemName","Steel","quantity","0")));}
  @Test void negativeTargetPrice(){assertThrows(ApiException.class,()->service.itemFields(item,Map.of("itemName","Steel","quantity","1","targetUnitPrice","-1")));}
  @Test void excessQuantityScale(){assertThrows(ApiException.class,()->service.itemFields(item,Map.of("itemName","Steel","quantity","1.0001")));}
  @Test void blankItemName(){assertThrows(ApiException.class,()->service.itemFields(item,Map.of("itemName"," ","quantity","1")));}
 }
 @Nested class EdgeTests {
  @Test void deadlinePassed(){rfq.rfqStatus=RfqStatus.OPEN;rfq.quotationSubmittionDeadline=OffsetDateTime.now().minusSeconds(1);assertThrows(ApiException.class,()->service.openForQuote(rfq,Map.of("industry","STEEL")));}
  @Test void emptyRfqBudget(){when(items.findAllByRfqId(rfq.id)).thenReturn(List.of());service.recalculateBudget(rfq);assertEquals(new BigDecimal("0.00"),rfq.budgetAmount);}
  @Test void noTargetPriceAddsZero(){item.quantity=BigDecimal.ONE;item.targetUnitPrice=null;when(items.findAllByRfqId(rfq.id)).thenReturn(List.of(item));service.recalculateBudget(rfq);assertEquals(new BigDecimal("0.00"),rfq.budgetAmount);}
  @Test void roundsOnlyTotal(){item.quantity=new BigDecimal("1.005");item.targetUnitPrice=new BigDecimal("1.00");when(items.findAllByRfqId(rfq.id)).thenReturn(List.of(item));service.recalculateBudget(rfq);assertEquals(new BigDecimal("1.01"),rfq.budgetAmount);}
  @Test void missingRfq(){when(rfqs.findById(rfq.id)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ApiException.class,()->service.own(rfq.id,actor(rfq.buyerCompanyId,"BUYER"),false)).status);}
 }
}
