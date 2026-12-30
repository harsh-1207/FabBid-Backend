package com.fabbid.auction.lifecycle.service.impl;

import static com.fabbid.auction.common.exception.ApiException.*;
import static com.fabbid.auction.common.util.ApiPayload.map;
import static com.fabbid.auction.common.util.ApiPayload.page;
import static com.fabbid.auction.common.util.BusinessValues.now;
import static com.fabbid.auction.common.util.BusinessValues.number;
import static com.fabbid.auction.common.util.RequestValidation.decimal;
import static com.fabbid.auction.common.util.RequestValidation.items;
import static com.fabbid.auction.common.util.RequestValidation.optional;
import static com.fabbid.auction.common.util.RequestValidation.reason;
import static com.fabbid.auction.common.util.RequestValidation.str;
import static com.fabbid.auction.common.util.RequestValidation.time;
import static com.fabbid.auction.common.util.RequestValidation.uuid;
import static com.fabbid.auction.common.util.RequestValidation.version;

import com.fabbid.auction.bidding.dto.mapper.AuctionParticipantMapper;
import com.fabbid.auction.bidding.entity.AuctionParticipant;
import com.fabbid.auction.bidding.entity.AuctionParticipantId;
import com.fabbid.auction.bidding.repository.AuctionParticipantRepository;
import com.fabbid.auction.bidding.service.AuctionBidService;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.feign.ProcurementClient;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.common.security.CompanyAccessPolicy;
import com.fabbid.auction.lifecycle.dto.mapper.AuctionMapper;
import com.fabbid.auction.lifecycle.dto.mapper.LifecycleRequestMapper;
import com.fabbid.auction.lifecycle.dto.request.CancelAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.FinalizeAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.ScheduleAuctionRequest;
import com.fabbid.auction.lifecycle.dto.request.UpdateAuctionRequest;
import com.fabbid.auction.lifecycle.entity.Auction;
import com.fabbid.auction.lifecycle.entity.AuctionStatusHistory;
import com.fabbid.auction.lifecycle.enums.AuctionAction;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.feign.OrderClient;
import com.fabbid.auction.lifecycle.repository.AuctionRepository;
import com.fabbid.auction.lifecycle.repository.AuctionStatusHistoryRepository;
import com.fabbid.auction.lifecycle.service.AuctionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AuctionServiceImpl implements AuctionService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final AuctionRepository auctionRepository;
  private final CompanyAccessPolicy companyAccess;
  private final ProcurementClient procurementClient;
  private final OrderClient orderClient;

  private final AuctionParticipantRepository auctionParticipantRepository;
  private final AuctionStatusHistoryRepository auctionStatusHistoryRepository;
  private final AuctionBidService auctionBidService;

  public AuctionServiceImpl(TransactionTemplate transactionTemplate,
      AuctionRepository auctionRepository,
      CompanyAccessPolicy companyAccess,
      ProcurementClient procurementClient,
      OrderClient orderClient,
      AuctionParticipantRepository auctionParticipantRepository,
      AuctionStatusHistoryRepository auctionStatusHistoryRepository,
      AuctionBidService auctionBidService) {
    this.transactionTemplate = transactionTemplate;
    this.auctionRepository = auctionRepository;
    this.companyAccess = companyAccess;
    this.procurementClient = procurementClient;
    this.orderClient = orderClient;
    this.auctionParticipantRepository = auctionParticipantRepository;
    this.auctionStatusHistoryRepository = auctionStatusHistoryRepository;
    this.auctionBidService = auctionBidService;
  }

  public Map<String, Object> create(ScheduleAuctionRequest request) {
    Map<String, Object> b = LifecycleRequestMapper.toFields(request);
    Actor actor = auth("BUYER");
    UUID rid = uuid(b, "rfqId");
    var r = rfq(rid);
    owner(actor, r);
    var out =
        transactionTemplate.execute(
            tx -> {
              Auction a = auctionRepository.findFirstByRfqId(rid);
              if (a != null) {
                state(
                    a.auctionStatus == AuctionStatus.SCHEDULED
                        && Set.of("PUBLISHED", "OPEN").contains(str(r, "rfqStatus")),
                    "Auction already exists");
                return AuctionMapper.toMap(a);
              }
              state(
                  "PUBLISHED".equals(str(r, "rfqStatus"))
                      && now().isBefore(time(r, "quotationSubmittionDeadline")),
                  "Only unexpired published RFQ");
              a = AuctionMapper.toEntity(request);
              a.rfqId = rid;
              a.currencyCode = str(r, "currencyCode");
              a.auctionNumber = number("AUC");
              schedule(a, b, r);
              auctionRepository.save(a);
              entityManager.flush();
              transition(
                  a, AuctionStatus.SCHEDULED, AuctionAction.CREATED, actor.id(), null);
              entityManager.flush();
              return AuctionMapper.toMap(a);
            });
    if ("PUBLISHED".equals(str(r, "rfqStatus")))
      procurementClient.syncAuction(rid, "open", map("auctionId", out.get("id")));
    return out;
  }

  public Map<String, Object> list(UUID rfqId, AuctionStatus status, int page, int size) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    List<Map<String, Object>> out = new ArrayList<>();
    for (Auction a : transactionTemplate.execute(tx -> auctionRepository.findAll())) {
      if ((rfqId != null && !Objects.equals(a.rfqId, rfqId)) || (status != null && a.auctionStatus != status))
        continue;
      try {
        visible(actor, a, rfq(a.rfqId));
        out.add(AuctionMapper.toMap(a));
      } catch (ApiException ex) {
        if (ex.status != 404) throw ex;
      }
    }
    return page(out, page, size);
  }

  public Map<String, Object> edit(UUID id, UpdateAuctionRequest request) {
    Map<String, Object> b = LifecycleRequestMapper.toFields(request);
    Actor actor = auth("BUYER", "ADMIN");
    var old = auction(id);
    var r = rfq(old.rfqId);
    owner(actor, r);
    var result =
        transactionTemplate.execute(
            tx -> {
              Auction a = auctionRepository.findLockedById(id).orElseThrow(ApiException::notFound);
              state(
                  a.auctionStatus == AuctionStatus.SCHEDULED && now().isBefore(a.startTime),
                  "Schedule frozen");
              version(b, a.version);
              schedule(a, b, r);
              a.updatedAt = now();
              entityManager.flush();
              return AuctionMapper.toMap(a);
            });
    for (var p : transactionTemplate.execute(tx -> roster(id)))
      companyAccess.notify(
          p.supplierCompanyId, "Auction rescheduled", str(result, "auctionNumber"), "AUCTION", id);
    return result;
  }

  public Map<String, Object> cancel(UUID id, CancelAuctionRequest request) {
    Map<String, Object> b = LifecycleRequestMapper.toFields(request);
    Actor actor = auth("BUYER", "ADMIN");
    var old = auction(id);
    owner(actor, rfq(old.rfqId));
    String reason = reason(b);
    var result =
        transactionTemplate.execute(
            tx -> {
              Auction a = auctionRepository.findLockedById(id).orElseThrow(ApiException::notFound);
              if (a.auctionStatus != AuctionStatus.CANCELLED) {
                state(
                    a.auctionStatus == AuctionStatus.SCHEDULED && now().isBefore(a.startTime),
                    "Cannot cancel after start");
                version(b, a.version);
                transition(
                    a, AuctionStatus.CANCELLED, AuctionAction.CANCELLED, actor.id(), reason);
              }
              entityManager.flush();
              return AuctionMapper.toMap(a);
            });
    procurementClient.syncAuction(old.rfqId, "cancel", map("auctionId", id, "reason", reason));
    for (var p : transactionTemplate.execute(tx -> roster(id)))
      companyAccess.notify(p.supplierCompanyId, "Auction cancelled", reason, "AUCTION", id);
    auctionBidService.event(id, "AUCTION_STATUS_CHANGED");
    return result;
  }

  public Map<String, Object> detail(UUID id) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    Auction a = auction(id);
    var r = rfq(a.rfqId);
    visible(actor, a, r);
    var qs = quotes(a.rfqId);
    return transactionTemplate.execute(
        tx -> {
          Auction cur = auctionRepository.findById(id).orElseThrow(ApiException::notFound);
          var m = AuctionMapper.toMap(cur);
          m.put("serverTime", now());
          m.put("standing", auctionBidService.standing(cur, auctionBidService.ranking(id, qs), actor, Map.of()));
          var p = actor.is("SUPPLIER") ? member(id, actor.id()) : null;
          m.put("participation", AuctionParticipantMapper.toMap(p));
          return m;
        });
  }

  public Map<String, Object> leaderboard(UUID id) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    Auction a = auction(id);
    visible(actor, a, rfq(a.rfqId));
    var qs = quotes(a.rfqId);
    Map<UUID, String> names = new HashMap<>();
    if (!actor.is("SUPPLIER"))
      for (var q : qs) {
        UUID s = uuid(q, "supplierCompanyId");
        names.put(s, str(companyAccess.eligibility(s), "companyName"));
      }
    return transactionTemplate.execute(
        tx ->
            auctionBidService.standing(
                auctionRepository.findById(id).orElseThrow(ApiException::notFound),
                auctionBidService.ranking(id, qs),
                actor,
                names));
  }

  public Map<String, Object> result(UUID id) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    Auction a = auction(id);
    visible(actor, a, rfq(a.rfqId));
    var qs = quotes(a.rfqId);
    var result =
        transactionTemplate.execute(
            tx ->
                auctionBidService.resultData(
                    auctionRepository.findById(id).orElseThrow(ApiException::notFound), qs));
    if (actor.is("SUPPLIER"))
      return map(
          "auctionId",
          id,
          "winnerAvailable",
          result.get("winnerAvailable"),
          "won",
          Objects.equals(actor.id(), result.get("winnerCompanyId")),
          "finalAmount",
          result.get("finalAmount"));
    result.remove("quotation");
    return result;
  }

  public Map<String, Object> finalizeAuction(UUID id, FinalizeAuctionRequest request) {
    Map<String, Object> b = LifecycleRequestMapper.toFields(request);
    Actor actor = auth("BUYER");
    var body = b == null ? Map.<String, Object>of() : b;
    var a = auction(id);
    var r = rfq(a.rfqId);
    owner(actor, r);
    var qs = quotes(a.rfqId);
    var result =
        transactionTemplate.execute(
            tx ->
                auctionBidService.resultData(
                    auctionRepository.findById(id).orElseThrow(ApiException::notFound), qs));
    state(Boolean.TRUE.equals(result.get("winnerAvailable")), "No eligible winner");
    if (body.get("expectedWinnerQuotationId") != null)
      state(
          Objects.equals(uuid(body, "expectedWinnerQuotationId"), uuid(result, "winnerQuotationId")),
          "Winner confirmation mismatch");
    if (body.get("expectedFinalAmount") != null)
      state(
          new BigDecimal(str(body, "expectedFinalAmount"))
                  .compareTo(new BigDecimal(str(result, "finalAmount")))
              == 0,
          "Final amount mismatch");
    Map<String, Object> prior = null;
    try {
      prior = orderClient.byAuction(id);
    } catch (ApiException ex) {
      if (ex.status != 404) throw ex;
    }
    if (prior == null && a.auctionStatus != AuctionStatus.COMPLETED)
      state(companyAccess.eligible(uuid(result, "winnerCompanyId")), "Winner no longer eligible");
    var rfqDetails = rfq(a.rfqId);
    Object deliveryDate = body.get("expectedDeliveryDate");
    if (deliveryDate == null) deliveryDate = rfqDetails.get("expectedDeliveryDate");
    if (prior == null && deliveryDate != null) {
      LocalDate date = LocalDate.parse(deliveryDate.toString());
      require(date.isAfter(a.endTime.atZoneSameInstant(ZoneId.of("Asia/Kolkata")).toLocalDate()) && date.isAfter(LocalDate.now(ZoneId.of("Asia/Kolkata"))), "Delivery date must follow auction closure and today");
    }
    var po =
        prior != null
            ? prior
            : orderClient.createFromAuction(
                map(
                    "auctionId",
                    id,
                    "buyerCompanyId",
                    actor.id(),
                    "deliveryAddress",
                    rfqDetails.get("deliveryLocation"),
                    "expectedDeliveryDate",
                    deliveryDate));
    procurementClient.syncAuction(a.rfqId, "award", map("auctionId", id));
    transactionTemplate.executeWithoutResult(
        tx -> {
          var locked = auctionRepository.findLockedById(id).orElseThrow(ApiException::notFound);
          if (locked.auctionStatus == AuctionStatus.CLOSED)
            transition(
                locked,
                AuctionStatus.COMPLETED,
                AuctionAction.FINALIZED,
                actor.id(),
                optional(body, "remarks", 1000));
        });
    auctionBidService.event(id, "AUCTION_FINALIZED");
    return po;
  }

  public Map<String, Object> purchaseOrder(UUID id) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    Auction a = auction(id);
    visible(actor, a, rfq(a.rfqId));
    var po = orderClient.byAuction(id);
    if (actor.is("SUPPLIER") && !Objects.equals(actor.id(), uuid(po, "supplierCompanyId"))) throw notFound();
    return po;
  }

  public void tick() {
    for (var a : transactionTemplate.execute(tx -> auctionRepository.findAll())) {
      try {
        if (a.auctionStatus == AuctionStatus.SCHEDULED && !now().isBefore(a.startTime))
          start(a);
        else if (a.auctionStatus == AuctionStatus.LIVE && !now().isBefore(a.endTime)) {
          transactionTemplate.executeWithoutResult(
              tx -> {
                var locked =
                    auctionRepository.findLockedById(a.id).orElseThrow(ApiException::notFound);
                if (locked.auctionStatus == AuctionStatus.LIVE && !now().isBefore(locked.endTime))
                  transition(
                      locked, AuctionStatus.CLOSED, AuctionAction.AUTO_CLOSED, null, null);
              });
          auctionBidService.event(a.id, "AUCTION_STATUS_CHANGED");
          var r = rfq(a.rfqId);
          companyAccess.notify(
              uuid(r, "buyerCompanyId"), "Auction closed", a.auctionNumber, "AUCTION", a.id);
          for (var p : transactionTemplate.execute(tx -> roster(a.id)))
            companyAccess.notify(
                p.supplierCompanyId, "Auction closed", a.auctionNumber, "AUCTION", a.id);
        } else if (a.auctionStatus == AuctionStatus.CANCELLED) {
          var r = rfq(a.rfqId);
          if (!"CANCELLED".equals(str(r, "rfqStatus")))
            procurementClient.syncAuction(
                a.rfqId, "cancel", map("auctionId", a.id, "reason", "Scheduled auction cancelled"));
        } else if (a.auctionStatus == AuctionStatus.SCHEDULED && now().isBefore(a.startTime)) {
          var r = rfq(a.rfqId);
          if ("PUBLISHED".equals(str(r, "rfqStatus"))
              && now().isBefore(time(r, "quotationSubmittionDeadline")))
            procurementClient.syncAuction(a.rfqId, "open", map("auctionId", a.id));
        }
      } catch (RuntimeException ex) {
        org.slf4j.LoggerFactory.getLogger(getClass())
            .warn("Auction reconciliation pending {}: {}", a.id, ex.getMessage());
      }
    }
  }

  public void checkRoom(Actor actor, UUID id) {
    companyAccess.active(actor, true, "BUYER", "SUPPLIER", "ADMIN");
    var a = auction(id);
    visible(actor, a, rfq(a.rfqId));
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

  private AuctionParticipant member(UUID id, UUID supplier) {
    return auctionParticipantRepository
        .findById(new AuctionParticipantId(id, supplier))
        .orElse(null);
  }

  private void owner(Actor actor, Map<String, Object> r) {
    actor.role("BUYER", "ADMIN");
    if (!actor.is("ADMIN")) actor.own(uuid(r, "buyerCompanyId"));
  }

  private List<Map<String, Object>> quotes(UUID rfq) {
    return items(procurementClient.submittedQuotes(rfq), "content");
  }

  private Map<String, Object> rfq(UUID id) {
    return procurementClient.rfqSnapshot(id);
  }

  private List<AuctionParticipant> roster(UUID id) {
    return auctionParticipantRepository.findAllByAuctionId(id);
  }

  private void schedule(Auction a, Map<String, Object> b, Map<String, Object> r) {
    a.startTime = time(b, "startTime");
    a.endTime = time(b, "endTime");
    a.minimumDecrement = new BigDecimal("0.01"); // legacy compatibility only
    a.remarks = optional(b, "remarks", 2000);
    require(
        a.startTime.isAfter(now())
            && a.startTime.isAfter(time(r, "quotationSubmittionDeadline"))
            && a.endTime.isAfter(a.startTime),
        "Invalid auction schedule");
    if (r.get("expectedDeliveryDate") != null && !str(r,"expectedDeliveryDate").isBlank())
      require(LocalDate.parse(str(r,"expectedDeliveryDate")).isAfter(a.endTime.atZoneSameInstant(ZoneId.of("Asia/Kolkata")).toLocalDate()), "Delivery date must follow auction closure");
  }

  private void start(Auction a) {
    procurementClient.syncAuction(a.rfqId, "freeze", map("auctionId", a.id));
    var qs = quotes(a.rfqId);
    var r = rfq(a.rfqId);
    Set<UUID> eligible = new HashSet<>();
    for (var q : qs) {
      var s = uuid(q, "supplierCompanyId");
      var e = companyAccess.eligibility(s);
      if ("ACTIVE".equals(str(e, "status"))
          && "APPROVED".equals(str(e, "verificationStatus"))
          && "SUPPLIER".equals(str(e, "companyRole"))
          && Objects.equals(str(e, "industry"), str(r, "industry"))) eligible.add(s);
    }
    transactionTemplate.executeWithoutResult(
        tx -> {
          Auction l = auctionRepository.findLockedById(a.id).orElseThrow(ApiException::notFound);
          if (l.auctionStatus != AuctionStatus.SCHEDULED || now().isBefore(l.startTime)) return;
          for (var p : roster(a.id))
            if (!eligible.contains(p.supplierCompanyId)) auctionParticipantRepository.delete(p);
          for (var supplier : eligible)
            if (member(a.id, supplier) == null) {
              var p = new AuctionParticipant();
              p.auctionId = a.id;
              p.supplierCompanyId = supplier;
              auctionParticipantRepository.save(p);
            }
          int n = eligible.size();
          if (n == 0)
            transition(l, AuctionStatus.CLOSED, AuctionAction.CLOSED_NO_PARTICIPANTS, null, null);
          else if (n == 1)
            transition(
                l, AuctionStatus.CLOSED, AuctionAction.CLOSED_SINGLE_PARTICIPANT, null, null);
          else if (!now().isBefore(l.endTime))
            transition(
                l,
                AuctionStatus.CLOSED,
                AuctionAction.AUTO_CLOSED,
                null,
                "Recovered after scheduled end");
          else transition(l, AuctionStatus.LIVE, AuctionAction.AUTO_STARTED, null, null);
        });
    auctionBidService.event(a.id, "AUCTION_STATUS_CHANGED");
    companyAccess.notify(
        uuid(r, "buyerCompanyId"), "Auction status changed", a.auctionNumber, "AUCTION", a.id);
    for (UUID s : eligible)
      companyAccess.notify(
          s, "Auction status changed", "Auction " + a.auctionNumber, "AUCTION", a.id);
  }

  private void transition(
      Auction a, AuctionStatus status, AuctionAction action, UUID actor, String remarks) {
    var h = new AuctionStatusHistory();
    h.auctionId = a.id;
    h.previousStatus = action == AuctionAction.CREATED ? null : a.auctionStatus;
    h.newStatus = status;
    h.action = action;
    h.changedBy = actor;
    h.remarks = remarks;
    auctionStatusHistoryRepository.save(h);
    a.auctionStatus = status;
    a.updatedAt = now();
  }

  private void visible(Actor actor, Auction a, Map<String, Object> r) {
    if (actor.is("ADMIN")) return;
    if (actor.is("BUYER") && Objects.equals(actor.id(), uuid(r, "buyerCompanyId"))) return;
    if (actor.is("SUPPLIER") && transactionTemplate.execute(tx -> member(a.id, actor.id()) != null))
      return;
    throw notFound();
  }
}
