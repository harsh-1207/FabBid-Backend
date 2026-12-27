package com.fabbid.procurement.rfq.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.ApiPayload.map;
import static com.fabbid.procurement.common.util.BusinessValues.now;
import static com.fabbid.procurement.common.util.RequestValidation.items;
import static com.fabbid.procurement.common.util.RequestValidation.optional;
import static com.fabbid.procurement.common.util.RequestValidation.str;
import static com.fabbid.procurement.common.util.RequestValidation.uuid;

import com.fabbid.procurement.common.exception.ApiException;
import com.fabbid.procurement.common.feign.AuctionClient;
import com.fabbid.procurement.common.feign.IdentityClient;
import com.fabbid.procurement.common.feign.OrderClient;
import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.common.security.CompanyAccessPolicy;
import com.fabbid.procurement.quotation.enums.QuotationStatus;
import com.fabbid.procurement.quotation.repository.QuotationRepository;
import com.fabbid.procurement.rfq.dto.mapper.RfqRequestMapper;
import com.fabbid.procurement.rfq.dto.request.AuctionSyncRequest;
import com.fabbid.procurement.rfq.entity.Rfq;
import com.fabbid.procurement.rfq.enums.RfqAction;
import com.fabbid.procurement.rfq.enums.RfqStatus;
import com.fabbid.procurement.rfq.repository.RfqRepository;
import com.fabbid.procurement.rfq.service.ProcurementInternalService;
import com.fabbid.procurement.rfq.service.RfqService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class ProcurementInternalServiceImpl implements ProcurementInternalService {
  @PersistenceContext private EntityManager entityManager;

  private final TransactionTemplate transactionTemplate;
  private final QuotationRepository quotationRepository;
  private final RfqRepository rfqRepository;
  private final CompanyAccessPolicy companyAccess;
  private final IdentityClient identityClient;
  private final AuctionClient auctionClient;
  private final OrderClient orderClient;

  private final RfqService rfqService;

  private final com.fabbid.procurement.quotation.service.QuotationService quotationService;

  public ProcurementInternalServiceImpl(com.fabbid.procurement.quotation.service.QuotationService quotationService, TransactionTemplate transactionTemplate,
      QuotationRepository quotationRepository,
      RfqRepository rfqRepository,
      CompanyAccessPolicy companyAccess,
      IdentityClient identityClient,
      AuctionClient auctionClient,
      OrderClient orderClient,
      RfqService rfqService) {
    this.transactionTemplate = transactionTemplate;
    this.quotationService = quotationService;
    this.quotationRepository = quotationRepository;
    this.rfqRepository = rfqRepository;
    this.companyAccess = companyAccess;
    this.identityClient = identityClient;
    this.auctionClient = auctionClient;
    this.orderClient = orderClient;
    this.rfqService = rfqService;
  }

  public Map<String, Object> snapshot(UUID id) {
    Actor.current().service("auction-service", "order-service");
    return transactionTemplate.execute(
        tx -> rfqService.detail(rfqRepository.findById(id).orElseThrow(ApiException::notFound)));
  }

  public Map<String, Object> snapshotQuotes(UUID id) {
    Actor.current().service("auction-service", "order-service");
    return transactionTemplate.execute(
        tx -> {
          rfqRepository.findById(id).orElseThrow(ApiException::notFound);
          return map(
              "content",
              quotationRepository.findAllByRfqId(id).stream()
                  .filter(
                      q ->
                          q.quotationStatus == QuotationStatus.SUBMITTED
                              || q.quotationStatus == QuotationStatus.ACCEPTED)
                  .map(quotationService::quoteView)
                  .toList());
        });
  }

  public Map<String, Object> sync(UUID id, String action, AuctionSyncRequest request) {
    Map<String, Object> b = RfqRequestMapper.toFields(request);
    Actor.current().service("auction-service");
    UUID auctionId = uuid(b, "auctionId");
    var auction = auctionClient.byRfq(id);
    state(Objects.equals(auctionId, uuid(auction, "id")), "Auction mismatch");
    Map<String, Object> po = action.equals("award") ? orderClient.byAuction(auctionId) : null;
    var result =
        transactionTemplate.execute(
            tx -> {
              Rfq r = rfqRepository.findLockedById(id).orElseThrow(ApiException::notFound);
              switch (action) {
                case "open" -> {
                  if (r.rfqStatus != RfqStatus.OPEN) {
                    state(
                        r.rfqStatus == RfqStatus.PUBLISHED
                            && now().isBefore(r.quotationSubmittionDeadline)
                            && "SCHEDULED".equals(str(auction, "auctionStatus")),
                        "Cannot open RFQ");
                    rfqService.transition(r, RfqStatus.OPEN, RfqAction.OPENED, r.buyerCompanyId, null);
                  }
                }
                case "cancel" -> {
                  if (r.rfqStatus != RfqStatus.CANCELLED) {
                    state(
                        "CANCELLED".equals(str(auction, "auctionStatus"))
                            && Set.of(RfqStatus.PUBLISHED, RfqStatus.OPEN, RfqStatus.CLOSED)
                                .contains(r.rfqStatus),
                        "Cannot cancel RFQ");
                    rfqService.transition(
                        r,
                        RfqStatus.CANCELLED,
                        RfqAction.CANCELLED,
                        r.buyerCompanyId,
                        optional(b, "reason", 1000));
                  }
                }
                case "freeze" -> {
                  state(!now().isBefore(r.quotationSubmittionDeadline), "Deadline not reached");
                  if (r.rfqStatus == RfqStatus.OPEN)
                    rfqService.transition(r, RfqStatus.CLOSED, RfqAction.AUTO_CLOSED, null, null);
                  state(r.rfqStatus == RfqStatus.CLOSED, "RFQ not closed");
                }
                case "award" -> {
                  state(
                      po != null
                          && Objects.equals(uuid(po, "rfqId"), r.id)
                          && Objects.equals(uuid(po, "auctionId"), auctionId),
                      "Order mismatch");
                  var q =
                      quotationRepository
                          .findLockedById(uuid(po, "quotationId"))
                          .orElseThrow(ApiException::notFound);
                  state(
                      Objects.equals(q.rfqId, r.id) && Objects.equals(q.supplierCompanyId, uuid(po, "supplierCompanyId")),
                      "Quote mismatch");
                  if (r.rfqStatus != RfqStatus.AWARDED) {
                    state(
                        r.rfqStatus == RfqStatus.CLOSED
                            && q.quotationStatus == QuotationStatus.SUBMITTED,
                        "Invalid award state");
                    q.quotationStatus = QuotationStatus.ACCEPTED;
                    rfqService.transition(
                        r, RfqStatus.AWARDED, RfqAction.AWARDED, r.buyerCompanyId, null);
                  }
                }
              }
              entityManager.flush();
              return rfqService.detail(r);
            });
    if (action.equals("open")) {
      try {
        for (var company : items(identityClient.matching(str(result, "industry")), "content"))
          companyAccess.notify(uuid(company, "id"), "New RFQ", str(result, "title"), "RFQ", id);
      } catch (RuntimeException ex) {
        org.slf4j.LoggerFactory.getLogger(getClass()).warn("RFQ notification fanout failed");
      }
    }
    return result;
  }


}
