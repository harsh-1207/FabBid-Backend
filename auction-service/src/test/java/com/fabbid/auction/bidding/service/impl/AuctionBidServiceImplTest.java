package com.fabbid.auction.bidding.service.impl;
import com.fabbid.auction.bidding.entity.*;
import com.fabbid.auction.bidding.repository.*;
import com.fabbid.auction.lifecycle.entity.Auction;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.repository.AuctionRepository;
import com.fabbid.auction.common.security.CompanyAccessPolicy;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.feign.ProcurementClient;
import java.util.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AuctionBidServiceImplTest {
 private final AuctionBidRepository bids=mock(AuctionBidRepository.class);
 private final AuctionParticipantRepository participants=mock(AuctionParticipantRepository.class);
 private final AuctionBidServiceImpl service=new AuctionBidServiceImpl(mock(TransactionTemplate.class),mock(AuctionRepository.class),bids,mock(CompanyAccessPolicy.class),mock(SimpMessagingTemplate.class),participants,mock(ProcurementClient.class));
 private final Auction auction=new Auction();
 private final UUID a=UUID.randomUUID(),b=UUID.randomUUID();
 private AuctionParticipant participant(UUID id){var p=new AuctionParticipant();p.auctionId=auction.id;p.supplierCompanyId=id;return p;}
 private Map<String,Object> quote(UUID id,String total,String submitted){return Map.of("supplierCompanyId",id.toString(),"id",UUID.randomUUID().toString(),"total",total,"submittedAt",submitted);}
 private AuctionBid bid(UUID id,String amount,boolean valid){var p=new AuctionBid();p.auctionId=auction.id;p.supplierCompanyId=id;p.amount=new BigDecimal(amount);p.isValid=valid;return p;}
 @BeforeEach void setup(){when(participants.findAllByAuctionId(auction.id)).thenReturn(List.of(participant(a),participant(b)));when(bids.findAllByAuctionId(auction.id)).thenReturn(List.of());}
 @Test void lowestQuoteFirst(){var ranked=service.ranking(auction.id,List.of(quote(a,"100.00","2026-01-01T00:00:00Z"),quote(b,"90.00","2026-01-02T00:00:00Z")));assertEquals(b,ranked.get(0).supplier());}
 @Test void earlierQuoteBreaksPriceTie(){var ranked=service.ranking(auction.id,List.of(quote(a,"100.00","2026-01-02T00:00:00Z"),quote(b,"100.00","2026-01-01T00:00:00Z")));assertEquals(b,ranked.get(0).supplier());}
 @Test void lowestValidBidWins(){when(bids.findAllByAuctionId(auction.id)).thenReturn(List.of(bid(a,"95.00",true),bid(a,"91.00",true),bid(b,"80.00",false)));var ranked=service.ranking(auction.id,List.of(quote(a,"100.00","2026-01-01T00:00:00Z"),quote(b,"98.00","2026-01-02T00:00:00Z")));assertEquals(a,ranked.get(0).supplier());assertEquals(new BigDecimal("91.00"),ranked.get(0).current());}
 @Test void unenrolledQuoteExcluded(){assertTrue(service.ranking(auction.id,List.of(quote(UUID.randomUUID(),"1.00","2026-01-01T00:00:00Z"))).isEmpty());}
 @Test void noWinnerWhenNoQuotes(){auction.auctionStatus=AuctionStatus.CLOSED;assertEquals(false,service.resultData(auction,List.of()).get("winnerAvailable"));}
 @Test void liveResultDenied(){auction.auctionStatus=AuctionStatus.LIVE;assertThrows(ApiException.class,()->service.resultData(auction,List.of()));}
 @Test void singleSupplierWinsAtQuote(){auction.auctionStatus=AuctionStatus.CLOSED;var result=service.resultData(auction,List.of(quote(a,"100.00","2026-01-01T00:00:00Z")));assertEquals(a,result.get("winnerCompanyId"));}
}
