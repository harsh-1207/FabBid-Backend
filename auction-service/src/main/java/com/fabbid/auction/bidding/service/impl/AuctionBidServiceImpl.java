package com.fabbid.auction.bidding.service.impl;

import static com.fabbid.auction.common.exception.ApiException.*;
import static com.fabbid.auction.common.util.ApiPayload.map;
import static com.fabbid.auction.common.util.BusinessValues.now;
import static com.fabbid.auction.common.util.RequestValidation.decimal;
import static com.fabbid.auction.common.util.RequestValidation.items;
import static com.fabbid.auction.common.util.RequestValidation.required;
import static com.fabbid.auction.common.util.RequestValidation.str;
import static com.fabbid.auction.common.util.RequestValidation.time;
import static com.fabbid.auction.common.util.RequestValidation.uuid;

import com.fabbid.auction.bidding.dto.mapper.AuctionBidMapper;
import com.fabbid.auction.bidding.dto.mapper.BiddingRequestMapper;
import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.dto.response.AuctionOffer;
import com.fabbid.auction.bidding.entity.AuctionBid;
import com.fabbid.auction.bidding.entity.AuctionParticipant;
import com.fabbid.auction.bidding.entity.AuctionParticipantId;
import com.fabbid.auction.bidding.enums.ParticipantStatus;
import com.fabbid.auction.bidding.repository.AuctionBidRepository;
import com.fabbid.auction.bidding.repository.AuctionParticipantRepository;
import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.feign.ProcurementClient;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.common.security.CompanyAccessPolicy;
import com.fabbid.auction.lifecycle.entity.Auction;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.repository.AuctionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AuctionBidServiceImpl implements AuctionBidService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final AuctionRepository auctionRepository;
  private final AuctionBidRepository auctionBidRepository;
  private final CompanyAccessPolicy companyAccess;

  private final SimpMessagingTemplate broker;
  private final AuctionParticipantRepository auctionParticipantRepository;
  private final ProcurementClient procurementClient;

  public AuctionBidServiceImpl(TransactionTemplate transactionTemplate,
      AuctionRepository auctionRepository,
      AuctionBidRepository auctionBidRepository,
      CompanyAccessPolicy companyAccess,
      SimpMessagingTemplate broker,
      AuctionParticipantRepository auctionParticipantRepository,
      ProcurementClient procurementClient) {
    this.transactionTemplate = transactionTemplate;
    this.auctionRepository = auctionRepository;
    this.auctionBidRepository = auctionBidRepository;
    this.companyAccess = companyAccess;
    this.broker = broker;
    this.auctionParticipantRepository = auctionParticipantRepository;
    this.procurementClient = procurementClient;
  }

  public Map<String, Object> bid(UUID id, BidRequest request) {
    Map<String, Object> b = BiddingRequestMapper.toFields(request);
    return bidFor(Actor.current(), id, b);
  }

  public Map<String, Object> bidFor(Actor actor, UUID id, Map<String, Object> b) {
    companyAccess.active(actor, true, "SUPPLIER");
    Auction a = auction(id);
    var qs = quotes(a.rfqId);
    BigDecimal amount = decimal(b, "amount", 18, 2, true, true);
    String key = required(b, "idempotencyKey", 100);
    var result =
        transactionTemplate.execute(
            tx -> {
              Auction locked =
                  auctionRepository.findLockedById(id).orElseThrow(ApiException::notFound);
              var p = member(id, actor.id());
              if (p == null) throw notFound();
              var old = auctionBidRepository.findFirstByAuctionIdAndIdempotencyKey(id, key);
              if (old != null) {
                state(
                    Objects.equals(old.supplierCompanyId, actor.id()) && old.amount.compareTo(amount) == 0,
                    "Idempotency key conflict");
                return ack(old, locked, ranking(id, qs));
              }
              live(locked);
              state(p.participantStatus == ParticipantStatus.JOINED, "Join before bidding");
              var ranked = ranking(id, qs);
              state(
                  !ranked.isEmpty() && ranked.stream().anyMatch(o -> Objects.equals(o.supplier(), actor.id())),
                  "Missing frozen quote");
              BigDecimal best = ranked.get(0).current();
              state(
                  amount.compareTo(best.subtract(locked.minimumDecrement)) <= 0,
                  "Bid must reduce current best by minimum decrement");
              var bid = new AuctionBid();
              bid.auctionId = id;
              bid.supplierCompanyId = actor.id();
              bid.amount = amount;
              bid.idempotencyKey = key;
              auctionBidRepository.save(bid);
              entityManager.flush();
              return ack(bid, locked, ranking(id, qs));
            });
    event(id, "BID_ACCEPTED");
    return result;
  }

  public Map<String, Object> bidHistory(UUID id) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    Auction a = auction(id);
    visible(actor, a, rfq(a.rfqId));
    return transactionTemplate.execute(
        tx ->
            map(
                "content",
                AuctionBidMapper.toMaps(
                    bids(id).stream()
                        .filter(b -> !actor.is("SUPPLIER") || Objects.equals(b.supplierCompanyId, actor.id()))
                        .sorted(Comparator.comparing((AuctionBid b) -> b.submittedAt).reversed())
                        .toList())));
  }

  private Map<String, Object> ack(AuctionBid b, Auction a, List<AuctionOffer> offers) {
    BigDecimal best = offers.isEmpty() ? null : offers.get(0).current();
    return map(
        "bidId",
        b.id,
        "auctionId",
        b.auctionId,
        "accepted",
        b.isValid,
        "amount",
        b.amount,
        "submittedAt",
        b.submittedAt,
        "idempotencyKey",
        b.idempotencyKey,
        "currentBestAmount",
        best,
        "nextMaximumAmount",
        best == null ? null : best.subtract(a.minimumDecrement).max(BigDecimal.ZERO));
  }

  private Auction auction(UUID id) {
    return transactionTemplate.execute(
        tx -> auctionRepository.findById(id).orElseThrow(ApiException::notFound));
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  private List<AuctionBid> bids(UUID id) {
    return auctionBidRepository.findAllByAuctionId(id);
  }

  public void event(UUID id, String type) {
    try {
      var a = auction(id);
      var qs = quotes(a.rfqId);
      Map<String, Object> m =
          transactionTemplate.execute(
              tx -> {
                var standing = ranking(id, qs);
                BigDecimal best =
                    standing.isEmpty() || a.auctionStatus == AuctionStatus.SCHEDULED
                        ? null
                        : standing.get(0).current();
                return map(
                    "type",
                    type,
                    "auctionId",
                    id,
                    "timestamp",
                    now(),
                    "auctionStatus",
                    a.auctionStatus,
                    "bestAmount",
                    best,
                    "nextMaximumAmount",
                    best == null ? null : best.subtract(a.minimumDecrement).max(BigDecimal.ZERO),
                    "eligibleParticipantCount",
                    standing.size(),
                    "validBidCount",
                    bids(id).stream().filter(b -> b.isValid).count(),
                    "endsAt",
                    a.endTime,
                    "resultAvailable",
                    a.auctionStatus == AuctionStatus.CLOSED
                        || a.auctionStatus == AuctionStatus.COMPLETED);
              });
      broker.convertAndSend("/topic/auctions/" + id + "/updates", m);
    } catch (RuntimeException e) {
      org.slf4j.LoggerFactory.getLogger(getClass()).warn("Event publication failed for {}", id);
    }
  }

  private void live(Auction a) {
    state(
        a.auctionStatus == AuctionStatus.LIVE
            && !now().isBefore(a.startTime)
            && now().isBefore(a.endTime),
        "Auction not live");
  }

  private AuctionParticipant member(UUID id, UUID supplier) {
    return auctionParticipantRepository
        .findById(new AuctionParticipantId(id, supplier))
        .orElse(null);
  }

  private List<Map<String, Object>> quotes(UUID rfq) {
    return items(procurementClient.submittedQuotes(rfq), "content");
  }

  public List<AuctionOffer> ranking(UUID auction, List<Map<String, Object>> qs) {
    Set<UUID> eligible = new HashSet<>();
    for (var p : roster(auction)) eligible.add(p.supplierCompanyId);
    Map<UUID, AuctionBid> latest = new HashMap<>();
    for (var b : bids(auction))
      if (b.isValid) {
        var old = latest.get(b.supplierCompanyId);
        if (old == null || b.amount.compareTo(old.amount) < 0) latest.put(b.supplierCompanyId, b);
      }
    List<AuctionOffer> offers = new ArrayList<>();
    for (var q : qs) {
      UUID supplier = uuid(q, "supplierCompanyId");
      if (!eligible.contains(supplier)) continue;
      BigDecimal original = new BigDecimal(str(q, "total"));
      var bid = latest.get(supplier);
      offers.add(
          new AuctionOffer(
              supplier,
              uuid(q, "id"),
              original,
              bid == null ? original : bid.amount,
              time(q, "submittedAt"),
              bid == null ? null : bid.id,
              q));
    }
    offers.sort(
        Comparator.comparing(AuctionOffer::current)
            .thenComparing(AuctionOffer::submitted)
            .thenComparing(o -> o.supplier().toString()));
    return offers;
  }

  public Map<String, Object> resultData(Auction a, List<Map<String, Object>> qs) {
    state(
        a.auctionStatus == AuctionStatus.CLOSED || a.auctionStatus == AuctionStatus.COMPLETED,
        "Auction not closed");
    var offers = ranking(a.id, qs);
    if (offers.isEmpty()) return map("auctionId", a.id, "rfqId", a.rfqId, "winnerAvailable", false);
    AuctionOffer w = offers.get(0);
    return map(
        "auctionId",
        a.id,
        "rfqId",
        a.rfqId,
        "winnerAvailable",
        true,
        "winnerCompanyId",
        w.supplier(),
        "winnerQuotationId",
        w.quote(),
        "winningBidId",
        w.bid(),
        "finalAmount",
        w.current(),
        "originalAmount",
        w.original(),
        "currencyCode",
        a.currencyCode,
        "quotation",
        w.source());
  }

  private Map<String, Object> rfq(UUID id) {
    return procurementClient.rfqSnapshot(id);
  }

  private List<AuctionParticipant> roster(UUID id) {
    return auctionParticipantRepository.findAllByAuctionId(id);
  }

  public Map<String, Object> standing(
      Auction a, List<AuctionOffer> offers, Actor actor, Map<UUID, String> names) {
    if (actor.is("SUPPLIER") && a.auctionStatus == AuctionStatus.SCHEDULED) {
      var own = offers.stream().filter(o -> Objects.equals(o.supplier(), actor.id())).findFirst();
      return map(
          "content",
          List.of(),
          "ownAmount",
          own.map(AuctionOffer::original).orElse(null),
          "participantCount",
          null,
          "bestAmount",
          null,
          "nextMaximumAmount",
          null);
    }
    List<Map<String, Object>> rows = new ArrayList<>();
    int i = 0;
    Integer rank = null;
    BigDecimal own = null;
    for (var o : offers) {
      i++;
      boolean mine = Objects.equals(actor.id(), o.supplier());
      if (mine) {
        rank = i;
        own = o.current();
      }
      if (!actor.is("SUPPLIER") || i <= 3 || mine)
        rows.add(
            actor.is("SUPPLIER")
                ? map(
                    "rank",
                    i,
                    "supplier",
                    mine ? "You" : "Supplier " + i,
                    "amount",
                    o.current(),
                    "own",
                    mine)
                : map(
                    "rank",
                    i,
                    "supplierCompanyId",
                    o.supplier(),
                    "supplierName",
                    names.get(o.supplier()),
                    "quotationId",
                    o.quote(),
                    "originalAmount",
                    o.original(),
                    "amount",
                    o.current()));
    }
    BigDecimal best = offers.isEmpty() ? null : offers.get(0).current();
    return map(
        "content",
        rows,
        "ownRank",
        rank,
        "ownAmount",
        own,
        "bestAmount",
        best,
        "nextMaximumAmount",
        best == null ? null : best.subtract(a.minimumDecrement).max(BigDecimal.ZERO),
        "participantCount",
        offers.size());
  }

  private void visible(Actor actor, Auction a, Map<String, Object> r) {
    if (actor.is("ADMIN")) return;
    if (actor.is("BUYER") && Objects.equals(actor.id(), uuid(r, "buyerCompanyId"))) return;
    if (actor.is("SUPPLIER") && transactionTemplate.execute(tx -> member(a.id, actor.id()) != null))
      return;
    throw notFound();
  }
}
