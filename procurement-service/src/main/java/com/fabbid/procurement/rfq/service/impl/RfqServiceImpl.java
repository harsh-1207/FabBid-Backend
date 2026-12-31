package com.fabbid.procurement.rfq.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.ApiPayload.map;
import static com.fabbid.procurement.common.util.ApiPayload.page;
import static com.fabbid.procurement.common.util.BusinessValues.now;
import static com.fabbid.procurement.common.util.BusinessValues.number;
import static com.fabbid.procurement.common.util.RequestValidation.date;
import static com.fabbid.procurement.common.util.RequestValidation.decimal;
import static com.fabbid.procurement.common.util.RequestValidation.enumValue;
import static com.fabbid.procurement.common.util.RequestValidation.items;
import static com.fabbid.procurement.common.util.RequestValidation.optional;
import static com.fabbid.procurement.common.util.RequestValidation.reason;
import static com.fabbid.procurement.common.util.RequestValidation.required;
import static com.fabbid.procurement.common.util.RequestValidation.str;
import static com.fabbid.procurement.common.util.RequestValidation.time;
import static com.fabbid.procurement.common.util.RequestValidation.version;

import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.feign.AuctionClient;
import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.common.security.CompanyAccessPolicy;
import com.fabbid.procurement.quotation.entity.Quotation;
import com.fabbid.procurement.quotation.repository.QuotationRepository;
import com.fabbid.procurement.rfq.dto.mapper.RfqDocumentMapper;
import com.fabbid.procurement.rfq.dto.mapper.RfqItemMapper;
import com.fabbid.procurement.rfq.dto.mapper.RfqMapper;
import com.fabbid.procurement.rfq.dto.mapper.RfqRequestMapper;
import com.fabbid.procurement.rfq.dto.request.CancelRfqRequest;
import com.fabbid.procurement.rfq.dto.request.PublishRfqRequest;
import com.fabbid.procurement.rfq.dto.request.RfqDeadlineRequest;
import com.fabbid.procurement.rfq.dto.request.RfqRequest;
import com.fabbid.procurement.rfq.entity.Rfq;
import com.fabbid.procurement.rfq.entity.RfqDocument;
import com.fabbid.procurement.rfq.entity.RfqItem;
import com.fabbid.procurement.rfq.entity.RfqStatusHistory;
import com.fabbid.procurement.rfq.enums.Industry;
import com.fabbid.procurement.rfq.enums.RfqAction;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import com.fabbid.procurement.rfq.repository.RfqDocumentRepository;
import com.fabbid.procurement.rfq.repository.RfqItemRepository;
import com.fabbid.procurement.rfq.repository.RfqRepository;
import com.fabbid.procurement.rfq.repository.RfqStatusHistoryRepository;
import com.fabbid.procurement.rfq.service.RfqService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class RfqServiceImpl implements RfqService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final RfqItemRepository rfqItemRepository;
  private final RfqRepository rfqRepository;
  private final CompanyAccessPolicy companyAccess;
  private final AuctionClient auctionClient;
  @org.springframework.beans.factory.annotation.Value("${fabbid.currencies}") private String currencies;

  private final RfqDocumentRepository rfqDocumentRepository;
  private final QuotationRepository quotationRepository;
  private final RfqStatusHistoryRepository rfqStatusHistoryRepository;

  public RfqServiceImpl(TransactionTemplate transactionTemplate,
      RfqItemRepository rfqItemRepository,
      RfqRepository rfqRepository,
      CompanyAccessPolicy companyAccess,
      AuctionClient auctionClient,
      RfqDocumentRepository rfqDocumentRepository,
      QuotationRepository quotationRepository,
      RfqStatusHistoryRepository rfqStatusHistoryRepository) {
    this.transactionTemplate = transactionTemplate;
    this.rfqItemRepository = rfqItemRepository;
    this.rfqRepository = rfqRepository;
    this.companyAccess = companyAccess;
    this.auctionClient = auctionClient;
    this.rfqDocumentRepository = rfqDocumentRepository;
    this.quotationRepository = quotationRepository;
    this.rfqStatusHistoryRepository = rfqStatusHistoryRepository;
  }

  public Map<String, Object> create(RfqRequest request) {
    Map<String, Object> b = RfqRequestMapper.toFields(request);
    Actor a = auth("BUYER");
    return transactionTemplate.execute(
        tx -> {
          Rfq r = RfqMapper.toEntity(request);
          r.rfqNumber = number("RFQ");
          r.buyerCompanyId = a.id();
          rfqFields(r, b);
          rfqRepository.save(r);
          entityManager.flush();
          for (var x : items(b, "items")) {
            RfqItem i = new RfqItem();
            i.rfqId = r.id;
            itemFields(i, x);
            rfqItemRepository.save(i);
          }
          recalculateBudget(r);
          transition(r, RfqStatus.DRAFT, RfqAction.CREATED, a.id(), null);
          entityManager.flush();
          return detail(r);
        });
  }

  public Map<String, Object> list(
      RfqStatus status, Industry industry, String q, int page, int size) {
    Actor a = Actor.current();
    var e = companyAccess.active(a, true, "BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(
        tx ->
            page(
                RfqMapper.toMaps(
                    rfqRepository.findAll().stream()
                        .filter(
                            r ->
                                canSee(r, a, e)
                                    && (!a.is("SUPPLIER")
                                        || r.rfqStatus == RfqStatus.OPEN
                                            && r.quotationSubmittionDeadline.isAfter(now()))
                                    && (status == null || r.rfqStatus == status)
                                    && (industry == null || r.industry == industry)
                                    && (q == null
                                        || r.title.toLowerCase().contains(q.toLowerCase())))
                        .sorted(Comparator.comparing((Rfq r) -> r.createdAt).reversed())
                        .toList()),
                page,
                size));
  }

  public Map<String, Object> get(UUID id) {
    Actor a = Actor.current();
    var e = companyAccess.active(a, true, "BUYER", "SUPPLIER", "ADMIN");
    return transactionTemplate.execute(
        tx -> {
          Rfq r = rfqRepository.findById(id).orElseThrow(ApiException::notFound);
          if (!canSee(r, a, e)) throw notFound();
          return detail(r);
        });
  }

  public Map<String, Object> update(UUID id, RfqRequest request) {
    Map<String, Object> b = RfqRequestMapper.toFields(request);
    Actor a = auth("BUYER", "ADMIN");
    return transactionTemplate.execute(
        tx -> {
          Rfq r = own(id, a, true);
          draft(r);
          version(b, r.version);
          rfqFields(r, b);
          recalculateBudget(r);
          entityManager.flush();
          return detail(r);
        });
  }

  public Map<String, Object> updateDeadline(UUID id, RfqDeadlineRequest request) {
    Actor a = auth("BUYER");
    return transactionTemplate.execute(tx -> {
      Rfq r = own(id, a, true);
      if (request.version() != null) version(map("version", request.version()), r.version);
      state(Set.of(RfqStatus.PUBLISHED, RfqStatus.OPEN, RfqStatus.CLOSED).contains(r.rfqStatus),
          "Only published RFQs can have their deadline edited");
      OffsetDateTime deadline = request.quotationSubmittionDeadline();
      require(deadline != null && deadline.isAfter(now()), "Deadline must be in the future");
      if(r.expectedDeliveryDate!=null)require(r.expectedDeliveryDate.isAfter(deadline.atZoneSameInstant(ZoneId.of("Asia/Kolkata")).toLocalDate()),"Delivery must follow quotation deadline");
      Map<String, Object> auction = null;
      try {
        auction = auctionClient.byRfq(id);
      } catch (ApiException ex) {
        if (ex.status != 404) throw ex;
      }
      if (auction != null) {
        OffsetDateTime start = time(auction, "startTime");
        state("SCHEDULED".equals(str(auction, "auctionStatus")) && now().isBefore(start),
            "Auction already started");
        require(deadline.isBefore(start), "Deadline must precede auction start");
      } else {
        state(r.rfqStatus == RfqStatus.PUBLISHED, "Auction not scheduled");
      }
      r.quotationSubmittionDeadline = deadline;
      r.updatedAt = now();
      if (r.rfqStatus == RfqStatus.CLOSED)
        transition(r, RfqStatus.OPEN, RfqAction.OPENED, a.id(), "Quotation deadline extended");
      entityManager.flush();
      return detail(r);
    });
  }

  public Map<String, Object> publish(UUID id, PublishRfqRequest request) {
    Map<String, Object> b = RfqRequestMapper.toFields(request);
    Actor a = auth("BUYER", "ADMIN");
    return transactionTemplate.execute(
        tx -> {
          Rfq r = own(id, a, true);
          draft(r);
          version(b == null ? Map.of() : b, r.version);
          state(r.quotationSubmittionDeadline.isAfter(now()), "Deadline passed");
          var ls = lines(id);
          state(
              !ls.isEmpty() && ls.stream().allMatch(i -> !docs(i.id).isEmpty()),
              "At least one item and document per item required");
          r.publishedAt = now();
          transition(r, RfqStatus.PUBLISHED, RfqAction.PUBLISHED, a.id(), null);
          entityManager.flush();
          return detail(r);
        });
  }

  public Map<String, Object> cancel(UUID id, CancelRfqRequest request) {
    Map<String, Object> b = RfqRequestMapper.toFields(request);
    Actor a = auth("BUYER", "ADMIN");
    transactionTemplate.execute(tx -> own(id, a, false));
    try {
      auctionClient.byRfq(id);
      throw conflict("Cancel scheduled auction instead");
    } catch (ApiException ex) {
      if (ex.status != 404) throw ex;
    }
    return transactionTemplate.execute(
        tx -> {
          var r = own(id, a, true);
          version(b, r.version);
          state(
              r.rfqStatus == RfqStatus.DRAFT || r.rfqStatus == RfqStatus.PUBLISHED,
              "Cancel scheduled auction instead");
          transition(r, RfqStatus.CANCELLED, RfqAction.CANCELLED, a.id(), reason(b));
          entityManager.flush();
          return RfqMapper.toMap(r);
        });
  }

  public void closeDue() {
    transactionTemplate.executeWithoutResult(
        tx -> {
          for (Rfq r :
              rfqRepository.findAllByRfqStatusAndQuotationSubmittionDeadlineLessThanEqual(
                  RfqStatus.OPEN, now())) {
            var locked = rfqRepository.findLockedById(r.id).orElseThrow(ApiException::notFound);
            if (locked.rfqStatus == RfqStatus.OPEN
                && !locked.quotationSubmittionDeadline.isAfter(now()))
              transition(locked, RfqStatus.CLOSED, RfqAction.AUTO_CLOSED, null, null);
          }
        });
  }

  private Actor auth(String... roles) {
    Actor a = Actor.current();
    companyAccess.active(a, true, roles);
    return a;
  }

  private boolean canSee(Rfq r, Actor a, Map<String, Object> eligibility) {
    return a.is("ADMIN")
        || a.is("BUYER") && Objects.equals(a.id(), r.buyerCompanyId)
        || a.is("SUPPLIER")
            && (r.rfqStatus == RfqStatus.OPEN
                    && r.industry.name().equals(str(eligibility, "industry"))
                || supplierQuote(r.id, a.id()) != null);
  }

  public Map<String, Object> detail(Rfq r) {
    var m = RfqMapper.toMap(r);
    m.put(
        "items",
        lines(r.id).stream()
            .map(
                i -> {
                  var v = RfqItemMapper.toMap(i);
                  v.put("documents", RfqDocumentMapper.toMaps(docs(i.id)));
                  return v;
                })
            .toList());
    return m;
  }

  public List<RfqDocument> docs(UUID id) {
    return rfqDocumentRepository.findAllByRfqItemId(id);
  }

  public void draft(Rfq r) {
    state(r.rfqStatus == RfqStatus.DRAFT, "RFQ is not a draft");
  }

  public RfqItem item(UUID rfq, UUID id) {
    RfqItem i = rfqItemRepository.findById(id).orElseThrow(ApiException::notFound);
    if (!Objects.equals(i.rfqId, rfq)) throw notFound();
    return i;
  }

  public void itemFields(RfqItem i, Map<String, Object> b) {
    i.itemName = required(b, "itemName", 255);
    i.description = optional(b, "description", 100000);
    i.quantity = decimal(b, "quantity", 15, 3, true, true);
    i.targetUnitPrice = decimal(b, "targetUnitPrice", 18, 2, false, false);
    i.technicalSpecification = optional(b, "technicalSpecification", 100000);
    i.updatedAt = now();
  }

  public List<RfqItem> lines(UUID id) {
    return rfqItemRepository.findAllByRfqId(id);
  }

  public void openForQuote(Rfq r, Map<String, Object> eligible) {
    state(
        r.rfqStatus == RfqStatus.OPEN && now().isBefore(r.quotationSubmittionDeadline),
        "RFQ quotations closed");
    if (!r.industry.name().equals(str(eligible, "industry"))) throw forbidden();
  }

  public Rfq own(UUID id, Actor a, boolean lock) {
    Rfq r =
        lock
            ? rfqRepository.findLockedById(id).orElseThrow(ApiException::notFound)
            : rfqRepository.findById(id).orElseThrow(ApiException::notFound);
    if (!a.is("ADMIN")) a.own(r.buyerCompanyId);
    return r;
  }

  private void rfqFields(Rfq r, Map<String, Object> b) {
    r.title = required(b, "title", 255);
    r.description = required(b, "description", 100000);
    r.industry = enumValue(b, "industry", Industry.class);
    r.currencyCode = required(b, "currencyCode", 3);
    require(
        Set.of(currencies.split(","))
            .contains(r.currencyCode),
        "Unsupported currency");
    r.quotationSubmittionDeadline = time(b, "quotationSubmittionDeadline");
    require(r.quotationSubmittionDeadline.isAfter(now()), "Deadline must be future");
    r.expectedDeliveryDate = date(b, "expectedDeliveryDate");
    if (r.expectedDeliveryDate != null)
      require(
          r.expectedDeliveryDate.isAfter(r.quotationSubmittionDeadline.atZoneSameInstant(ZoneId.of("Asia/Kolkata")).toLocalDate()), "Invalid delivery date");
    if(r.budgetAmount == null) r.budgetAmount = BigDecimal.ZERO;
    r.deliveryLocation = required(b, "deliveryLocation", 500);
    r.termsAndConditions = optional(b, "termsAndConditions", 100000);
    r.updatedAt = now();
  }

  public void recalculateBudget(Rfq r) {
    entityManager.flush();
    r.budgetAmount = rfqItemRepository.findAllByRfqId(r.id).stream().map(i -> i.quantity.multiply(i.targetUnitPrice == null ? BigDecimal.ZERO : i.targetUnitPrice)).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
  }
  private Quotation supplierQuote(UUID rfq, UUID supplier) {
    return quotationRepository.findFirstByRfqIdAndSupplierCompanyId(rfq, supplier);
  }

  public void transition(Rfq r, RfqStatus next, RfqAction action, UUID actor, String remarks) {
    var h = new RfqStatusHistory();
    h.rfqId = r.id;
    h.previousStatus = action == RfqAction.CREATED ? null : r.rfqStatus;
    h.newStatus = next;
    h.action = action;
    h.changedBy = actor;
    h.remarks = remarks;
    rfqStatusHistoryRepository.save(h);
    r.rfqStatus = next;
    r.updatedAt = now();
  }
}
