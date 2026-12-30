package com.fabbid.procurement.quotation.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.ApiPayload.map;
import static com.fabbid.procurement.common.util.ApiPayload.page;
import static com.fabbid.procurement.common.util.BusinessValues.now;
import static com.fabbid.procurement.common.util.BusinessValues.number;
import static com.fabbid.procurement.common.util.RequestValidation.decimal;
import static com.fabbid.procurement.common.util.RequestValidation.integer;
import static com.fabbid.procurement.common.util.RequestValidation.items;
import static com.fabbid.procurement.common.util.RequestValidation.optional;
import static com.fabbid.procurement.common.util.RequestValidation.reason;
import static com.fabbid.procurement.common.util.RequestValidation.str;
import static com.fabbid.procurement.common.util.RequestValidation.time;
import static com.fabbid.procurement.common.util.RequestValidation.uuid;
import static com.fabbid.procurement.common.util.RequestValidation.version;

import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.feign.AuctionClient;
import com.fabbid.procurement.common.feign.OrderClient;
import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.common.security.CompanyAccessPolicy;
import com.fabbid.procurement.quotation.dto.mapper.QuotationItemMapper;
import com.fabbid.procurement.quotation.dto.mapper.QuotationMapper;
import com.fabbid.procurement.quotation.dto.mapper.QuotationRequestMapper;
import com.fabbid.procurement.quotation.dto.request.QuotationActionRequest;
import com.fabbid.procurement.quotation.dto.request.QuotationRequest;
import com.fabbid.procurement.quotation.entity.Quotation;
import com.fabbid.procurement.quotation.entity.QuotationItem;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import com.fabbid.procurement.quotation.repository.QuotationItemRepository;
import com.fabbid.procurement.quotation.repository.QuotationRepository;
import com.fabbid.procurement.quotation.service.QuotationService;
import com.fabbid.procurement.rfq.entity.Rfq;
import com.fabbid.procurement.rfq.repository.RfqRepository;
import com.fabbid.procurement.rfq.service.RfqService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class QuotationServiceImpl implements QuotationService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final QuotationRepository quotationRepository;
  private final RfqRepository rfqRepository;
  private final CompanyAccessPolicy companyAccess;
  private final AuctionClient auctionClient;
  private final OrderClient orderClient;
  private final RfqService rfqService;

  private final QuotationItemRepository quotationItemRepository;

  public QuotationServiceImpl(TransactionTemplate transactionTemplate,
      QuotationRepository quotationRepository,
      RfqRepository rfqRepository,
      CompanyAccessPolicy companyAccess,
      AuctionClient auctionClient,
      OrderClient orderClient,
      RfqService rfqService,
      QuotationItemRepository quotationItemRepository) {
    this.transactionTemplate = transactionTemplate;
    this.quotationRepository = quotationRepository;
    this.rfqRepository = rfqRepository;
    this.companyAccess = companyAccess;
    this.auctionClient = auctionClient;
    this.orderClient = orderClient;

    this.rfqService = rfqService;
    this.quotationItemRepository = quotationItemRepository;
  }

  public Map<String, Object> createQuote(UUID rfqId, QuotationRequest request) {
    Map<String, Object> b = QuotationRequestMapper.toFields(request);
    Actor a = Actor.current();
    var e = companyAccess.active(a, true, "SUPPLIER");
    return transactionTemplate.execute(
        tx -> {
          Rfq r = rfqRepository.findLockedById(rfqId).orElseThrow(ApiException::notFound);
          rfqService.openForQuote(r, e);
          Quotation q = supplierQuote(rfqId, a.id());
          if (q != null) {
            state(
                q.quotationStatus == QuotationStatus.DRAFT
                    || q.quotationStatus == QuotationStatus.WITHDRAWN,
                "Quotation already submitted");
            q.quotationStatus = QuotationStatus.DRAFT;
          } else {
            q = QuotationMapper.toEntity(request);
            q.rfqId = rfqId;
            q.supplierCompanyId = a.id();
            q.quoteNumber = number("QT");
            quotationRepository.save(q);
            entityManager.flush();
          }
          quoteFields(q, b);
          entityManager.flush();
          return quoteView(q);
        });
  }

  public Map<String, Object> quotes(UUID rfqId, QuotationStatus status, int page, int size) {
    Actor a = auth("BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(
        tx ->
            page(
                quotationRepository.findAll().stream()
                    .filter(
                        q ->
                            quoteVisible(q, a)
                                && (rfqId == null || Objects.equals(rfqId, q.rfqId))
                                && (status == null || status == q.quotationStatus))
                    .sorted(Comparator.comparing((Quotation q) -> q.updatedAt).reversed())
                    .map(this::quoteView)
                    .toList(),
                page,
                size));
  }

  public Map<String, Object> rfqQuotes(UUID rfqId, int page, int size) {
    rfqService.get(rfqId);
    return quotes(rfqId, null, page, size);
  }

  public Map<String, Object> quote(UUID id) {
    Actor a = auth("BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(
        tx -> {
          Quotation q = quotationRepository.findById(id).orElseThrow(ApiException::notFound);
          if (!quoteVisible(q, a)) throw notFound();
          return quoteView(q);
        });
  }

  public Map<String, Object> updateQuote(UUID id, QuotationRequest request) {
    Map<String, Object> b = QuotationRequestMapper.toFields(request);
    Actor a = Actor.current();
    var e = companyAccess.active(a, true, "SUPPLIER");
    return transactionTemplate.execute(
        tx -> {
          Quotation q = quotationRepository.findById(id).orElseThrow(ApiException::notFound);
          a.own(q.supplierCompanyId);
          Rfq r = rfqRepository.findLockedById(q.rfqId).orElseThrow(ApiException::notFound);
          q = quotationRepository.findLockedById(id).orElseThrow(ApiException::notFound);
          rfqService.openForQuote(r, e);
          version(b, q.version);
          state(
              q.quotationStatus == QuotationStatus.DRAFT
                  || q.quotationStatus == QuotationStatus.WITHDRAWN,
              "Cannot edit submitted quote");
          q.quotationStatus = QuotationStatus.DRAFT;
          quoteFields(q, b);
          entityManager.flush();
          return quoteView(q);
        });
  }

  public Map<String, Object> quoteAction(UUID id, String action, QuotationActionRequest request) {
    Map<String, Object> b = QuotationRequestMapper.toFields(request);
    var body = b == null ? Map.<String, Object>of() : b;
    Actor a = Actor.current();
    Map<String, Object> e;
    if (a.is("ADMIN")) {
      companyAccess.active(a, true, "ADMIN");
      UUID supplier =
          transactionTemplate.execute(
              tx ->
                  quotationRepository
                      .findById(id)
                      .orElseThrow(ApiException::notFound)
                      .supplierCompanyId);
      e = companyAccess.eligibility(supplier);
      if (action.equals("submit"))
        state(
            "ACTIVE".equals(str(e, "status")) && "APPROVED".equals(str(e, "verificationStatus")),
            "Supplier not eligible");
    } else e = companyAccess.active(a, true, action.equals("reject") ? "BUYER" : "SUPPLIER");
    UUID rfq =
        transactionTemplate.execute(
            tx -> quotationRepository.findById(id).orElseThrow(ApiException::notFound).rfqId);
    var auction = auctionClient.byRfq(rfq);
    UUID auctionId = uuid(auction, "id");
    OffsetDateTime start = time(auction, "startTime");
    var result =
        transactionTemplate.execute(
            tx -> {
              Rfq r = rfqRepository.findLockedById(rfq).orElseThrow(ApiException::notFound);
              Quotation q =
                  quotationRepository.findLockedById(id).orElseThrow(ApiException::notFound);
              if (!a.is("ADMIN")) {
                if (action.equals("reject")) a.own(r.buyerCompanyId);
                else a.own(q.supplierCompanyId);
              }
              state(
                  now().isBefore(start) && "SCHEDULED".equals(str(auction, "auctionStatus")),
                  "Auction already started");
              version(body, q.version);
              if (action.equals("submit")) {
                rfqService.openForQuote(r, e);
                if (q.quotationStatus != QuotationStatus.SUBMITTED) {
                  state(
                      q.quotationStatus == QuotationStatus.DRAFT
                          || q.quotationStatus == QuotationStatus.WITHDRAWN,
                      "Cannot submit");
                  var ls = rfqService.lines(r.id);
                  var ps = prices(q.id);
                  state(
                      !ls.isEmpty()
                          && ps.size() == ls.size()
                          && ps.stream()
                              .map(p -> p.rfqItemId)
                              .collect(java.util.stream.Collectors.toSet())
                              .equals(
                                  ls.stream()
                                      .map(i -> i.id)
                                      .collect(java.util.stream.Collectors.toSet())),
                      "Complete all RFQ items");
                  var total = (BigDecimal) quoteView(q).get("total");
                  require(total.precision() <= 18, "Quote total overflow");
                  q.submittedAt = now();
                  q.quotationStatus = QuotationStatus.SUBMITTED;
                }
              } else if (action.equals("withdraw")) {
                rfqService.openForQuote(r, e);
                state(q.quotationStatus != QuotationStatus.ACCEPTED, "Already awarded");
                q.quotationStatus = QuotationStatus.WITHDRAWN;
              } else {
                reason(body);
                state(q.quotationStatus == QuotationStatus.SUBMITTED, "Quote is not submitted");
                q.quotationStatus = QuotationStatus.DRAFT;
              }
              q.updatedAt = now();
              entityManager.flush();
              return quoteView(q);
            });
    UUID supplier = uuid(result, "supplierCompanyId");
    auctionClient.updateParticipant(
        auctionId,
        action.equals("submit") ? "enroll" : "unenroll",
        map("supplierCompanyId", supplier, "quotationId", id));
    if (action.equals("reject"))
      companyAccess.notify(supplier, "Quotation rejected", reason(body), "QUOTATION", id);
    else {
      UUID buyer =
          transactionTemplate.execute(
              tx -> rfqRepository.findById(rfq).orElseThrow(ApiException::notFound).buyerCompanyId);
      companyAccess.notify(
          buyer, "Quotation " + action, "Quotation " + str(result, "quoteNumber"), "QUOTATION", id);
    }
    return result;
  }

  public Map<String, Object> associatedAuction(UUID id) {
    auth("BUYER", "SUPPLIER");
    var q = quote(id);
    var auction = auctionClient.byRfq(uuid(q, "rfqId"));
    return map("id", auction.get("id"), "rfqId", auction.get("rfqId"),
        "auctionNumber", auction.get("auctionNumber"), "auctionStatus", auction.get("auctionStatus"),
        "startTime", auction.get("startTime"), "endTime", auction.get("endTime"),
        "currencyCode", auction.get("currencyCode"), "minimumDecrement", auction.get("minimumDecrement"));
  }

  public Map<String, Object> supplierProfile(UUID id) {
    auth("BUYER");
    var q = quote(id);
    UUID supplier = uuid(q, "supplierCompanyId");
    return map("company", companyAccess.supplierProfile(supplier), "rating", orderClient.rating(supplier));
  }

  public Map<String, Object> rating(UUID id) {
    auth("BUYER");
    var q = quote(id);
    return orderClient.rating(uuid(q, "supplierCompanyId"));
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  private List<QuotationItem> prices(UUID id) {
    return quotationItemRepository.findAllByQuotationId(id);
  }

  private void quoteFields(Quotation q, Map<String, Object> b) {
    q.remarks = optional(b, "remarks", 2000);
    q.updatedAt = now();
    if (!b.containsKey("items")) return;
    var existing = prices(q.id);
    Map<UUID, QuotationItem> old = new HashMap<>();
    for (var p : existing) old.put(p.rfqItemId, p);
    Set<UUID> seen = new HashSet<>();
    for (var x : items(b, "items")) {
      UUID rid = uuid(x, "rfqItemId");
      rfqService.item(q.rfqId, rid);
      require(seen.add(rid), "Duplicate RFQ item");
      QuotationItem p = old.remove(rid);
      if (p == null) {
        p = new QuotationItem();
        p.quotationId = q.id;
        p.rfqItemId = rid;
        quotationItemRepository.save(p);
      }
      p.unitPrice = decimal(x, "unitPrice", 18, 2, true, false);
      p.leadTimeDays =
          x.get("leadTimeDays") == null ? null : integer(x, "leadTimeDays", 0, Integer.MAX_VALUE);
      p.remarks = optional(x, "remarks", 1000);
    }
    for (var p : old.values()) quotationItemRepository.delete(p);
  }

  public Map<String, Object> quoteView(Quotation q) {
    var result = QuotationMapper.toMap(q);
    BigDecimal total = BigDecimal.ZERO;
    List<Map<String, Object>> ls = new ArrayList<>();
    for (var p : prices(q.id)) {
      var i = rfqService.item(q.rfqId, p.rfqItemId);
      BigDecimal amount = p.unitPrice.multiply(i.quantity).setScale(2, RoundingMode.HALF_UP);
      total = total.add(amount);
      var v = QuotationItemMapper.toMap(p);
      v.put("lineTotal", amount);
      v.put("quantity", i.quantity);
      v.put("itemName", i.itemName);
      v.put("description", i.description);
      ls.add(v);
    }
    result.put("items", ls);
    result.put("total", total);
    return result;
  }

  private boolean quoteVisible(Quotation q, Actor a) {
    return a.is("ADMIN")
        || a.is("SUPPLIER") && Objects.equals(q.supplierCompanyId, a.id())
        || a.is("BUYER")
            && Objects.equals(
                rfqRepository.findById(q.rfqId).orElseThrow(ApiException::notFound).buyerCompanyId,
                a.id())
            && Set.of(QuotationStatus.SUBMITTED, QuotationStatus.ACCEPTED)
                .contains(q.quotationStatus);
  }

  private Quotation supplierQuote(UUID rfq, UUID supplier) {
    return quotationRepository.findFirstByRfqIdAndSupplierCompanyId(rfq, supplier);
  }
}
