package com.fabbid.auction.bidding.controller;
import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.security.Actor;
import java.util.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AuctionWebSocketControllerTest {
 private final AuctionBidService service=mock(AuctionBidService.class);
 private final AuctionWebSocketController controller=new AuctionWebSocketController(service);
 private final UUID id=UUID.randomUUID();
 private final Actor actor=new Actor("COMPANY",UUID.randomUUID(),"SUPPLIER",null,null,Long.MAX_VALUE);
 private final BidRequest request=new BidRequest(new BigDecimal("98.00"),"bid-key");
 @Test void acceptedBidReturnsAcknowledgement(){var result=Map.<String,Object>of("accepted",true);when(service.bidFor(eq(actor),eq(id),anyMap())).thenReturn(result);assertSame(result,controller.bid(id,request,actor));verify(service).bidFor(eq(actor),eq(id),argThat(m->"bid-key".equals(m.get("idempotencyKey"))));}
 @Test void missingPrincipalRejected(){assertThrows(ApiException.class,()->controller.bid(id,request,null));verifyNoInteractions(service);}
 @Test void nonActorPrincipalRejected(){assertThrows(ApiException.class,()->controller.bid(id,request,()->"anonymous"));verifyNoInteractions(service);}
 @Test void rejectedBidContainsKeyAndReason(){when(service.bidFor(eq(actor),eq(id),anyMap())).thenThrow(ApiException.conflict("Auction not live"));var result=controller.bid(id,request,actor);assertEquals(false,result.get("accepted"));assertEquals("bid-key",result.get("idempotencyKey"));assertEquals("Auction not live",result.get("rejectionReason"));}
}
