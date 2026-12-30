package com.fabbid.auction.bidding.service.impl;

import static com.fabbid.auction.common.exception.ApiException.*;
import static com.fabbid.auction.common.util.ApiPayload.map;
import static com.fabbid.auction.common.util.BusinessValues.now;
import static com.fabbid.auction.common.util.RequestValidation.str;
import static com.fabbid.auction.common.util.RequestValidation.uuid;

import com.fabbid.auction.bidding.dto.mapper.AuctionParticipantMapper;
import com.fabbid.auction.bidding.entity.AuctionParticipant;
import com.fabbid.auction.bidding.entity.AuctionParticipantId;
import com.fabbid.auction.bidding.enums.ParticipantStatus;
import com.fabbid.auction.bidding.repository.AuctionParticipantRepository;
import com.fabbid.auction.bidding.service.AuctionParticipantService;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.feign.ProcurementClient;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.common.security.CompanyAccessPolicy;
import com.fabbid.auction.lifecycle.entity.Auction;
import com.fabbid.auction.lifecycle.enums.AuctionStatus;
import com.fabbid.auction.lifecycle.repository.AuctionRepository;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AuctionParticipantServiceImpl implements AuctionParticipantService {
  private final TransactionTemplate transactionTemplate;
  private final AuctionRepository auctionRepository;
  private final CompanyAccessPolicy companyAccess;

  private final AuctionParticipantRepository auctionParticipantRepository;
  private final ProcurementClient procurementClient;

  public AuctionParticipantServiceImpl(TransactionTemplate transactionTemplate,
      AuctionRepository auctionRepository,
      CompanyAccessPolicy companyAccess,
      AuctionParticipantRepository auctionParticipantRepository,
      ProcurementClient procurementClient) {
    this.transactionTemplate = transactionTemplate;
    this.auctionRepository = auctionRepository;
    this.companyAccess = companyAccess;
    this.auctionParticipantRepository = auctionParticipantRepository;
    this.procurementClient = procurementClient;
  }

  public Map<String, Object> participants(UUID id) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    var a = auction(id);
    visible(actor, a, rfq(a.rfqId));
    var ps = transactionTemplate.execute(tx -> roster(id));
    List<Map<String, Object>> out = new ArrayList<>();
    for (var p : ps)
      if (!actor.is("SUPPLIER") || Objects.equals(p.supplierCompanyId, actor.id())) {
        var m = AuctionParticipantMapper.toMap(p);
        if (!actor.is("SUPPLIER"))
          m.put("supplierName", str(companyAccess.eligibility(p.supplierCompanyId), "companyName"));
        out.add(m);
      }
    return map("content", out);
  }

  public Map<String, Object> join(UUID id) {
    Actor actor = auth("SUPPLIER");
    return transactionTemplate.execute(
        tx -> {
          var a = auctionRepository.findLockedById(id).orElseThrow(ApiException::notFound);
          live(a);
          var p = member(id, actor.id());
          if (p == null) throw notFound();
          p.participantStatus = ParticipantStatus.JOINED;
          return AuctionParticipantMapper.toMap(p);
        });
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

  private Map<String, Object> rfq(UUID id) {
    return procurementClient.rfqSnapshot(id);
  }

  private List<AuctionParticipant> roster(UUID id) {
    return auctionParticipantRepository.findAllByAuctionId(id);
  }

  private void visible(Actor actor, Auction a, Map<String, Object> r) {
    if (actor.is("ADMIN")) return;
    if (actor.is("BUYER") && Objects.equals(actor.id(), uuid(r, "buyerCompanyId"))) return;
    if (actor.is("SUPPLIER") && transactionTemplate.execute(tx -> member(a.id, actor.id()) != null))
      return;
    throw notFound();
  }
}
