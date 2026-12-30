package com.fabbid.auction.lifecycle.service.impl;

import static com.fabbid.auction.common.exception.ApiException.*;
import static com.fabbid.auction.common.util.ApiPayload.map;
import static com.fabbid.auction.common.util.BusinessValues.now;
import static com.fabbid.auction.common.util.RequestValidation.items;
import static com.fabbid.auction.common.util.RequestValidation.str;
import static com.fabbid.auction.common.util.RequestValidation.uuid;

import com.fabbid.auction.bidding.dto.mapper.BiddingRequestMapper;
import com.fabbid.auction.bidding.dto.request.ParticipantRequest;
import com.fabbid.auction.bidding.entity.AuctionParticipant;
import com.fabbid.auction.bidding.entity.AuctionParticipantId;
import com.fabbid.auction.bidding.repository.AuctionParticipantRepository;
import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.feign.ProcurementClient;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.lifecycle.dto.mapper.AuctionMapper;
import com.fabbid.auction.lifecycle.entity.Auction;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.repository.AuctionRepository;
import com.fabbid.auction.lifecycle.service.AuctionInternalService;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AuctionInternalServiceImpl implements AuctionInternalService {
  private final TransactionTemplate transactionTemplate;
  private final AuctionParticipantRepository auctionParticipantRepository;
  private final AuctionRepository auctionRepository;

  private final ProcurementClient procurementClient;
  private final AuctionBidService auctionBidService;

  public AuctionInternalServiceImpl(TransactionTemplate transactionTemplate,
      AuctionParticipantRepository auctionParticipantRepository,
      AuctionRepository auctionRepository,
      ProcurementClient procurementClient,
      AuctionBidService auctionBidService) {
    this.transactionTemplate = transactionTemplate;
    this.auctionParticipantRepository = auctionParticipantRepository;
    this.auctionRepository = auctionRepository;
    this.procurementClient = procurementClient;
    this.auctionBidService = auctionBidService;
  }

  public Map<String, Object> byRfq(UUID id) {
    Actor.current().service("procurement-service", "order-service");
    return transactionTemplate.execute(
        tx -> {
          Auction a = auctionRepository.findFirstByRfqId(id);
          if (a == null) throw notFound();
          return AuctionMapper.toMap(a);
        });
  }

  public Map<String, Object> snapshot(UUID id) {
    Actor.current().service("procurement-service", "order-service");
    var a = auction(id);
    var qs = quotes(a.rfqId);
    return transactionTemplate.execute(
        tx -> {
          var m = AuctionMapper.toMap(auctionRepository.findById(id).orElseThrow(ApiException::notFound));
          if (a.auctionStatus == AuctionStatus.CLOSED || a.auctionStatus == AuctionStatus.COMPLETED)
            m.put("result", auctionBidService.resultData(a, qs));
          return m;
        });
  }

  public Map<String, Object> enroll(UUID id, String action, ParticipantRequest request) {
    Map<String, Object> b = BiddingRequestMapper.toFields(request);
    Actor.current().service("procurement-service");
    UUID supplier = uuid(b, "supplierCompanyId"), qid = uuid(b, "quotationId");
    var a = auction(id);
    var qs = quotes(a.rfqId);
    boolean submitted =
        qs.stream()
            .anyMatch(
                q ->
                    Objects.equals(uuid(q, "id"), qid)
                        && Objects.equals(uuid(q, "supplierCompanyId"), supplier)
                        && "SUBMITTED".equals(str(q, "quotationStatus")));
    state(action.equals("enroll") == submitted, "Quotation membership changed; retry");
    var result =
        transactionTemplate.execute(
            tx -> {
              var locked = auctionRepository.findLockedById(id).orElseThrow(ApiException::notFound);
              state(
                  locked.auctionStatus == AuctionStatus.SCHEDULED
                      && now().isBefore(locked.startTime),
                  "Roster frozen");
              var p = member(id, supplier);
              if (submitted && p == null) {
                p = new AuctionParticipant();
                p.auctionId = id;
                p.supplierCompanyId = supplier;
                auctionParticipantRepository.save(p);
              } else if (!submitted && p != null) auctionParticipantRepository.delete(p);
              return map("enrolled", submitted);
            });
    auctionBidService.event(id, "PARTICIPANT_CHANGED");
    return result;
  }

  private Auction auction(UUID id) {
    return transactionTemplate.execute(
        tx -> auctionRepository.findById(id).orElseThrow(ApiException::notFound));
  }

  private AuctionParticipant member(UUID id, UUID supplier) {
    return auctionParticipantRepository
        .findById(new AuctionParticipantId(id, supplier))
        .orElse(null);
  }

  private List<Map<String, Object>> quotes(UUID rfq) {
    return items(procurementClient.submittedQuotes(rfq), "content");
  }
}
