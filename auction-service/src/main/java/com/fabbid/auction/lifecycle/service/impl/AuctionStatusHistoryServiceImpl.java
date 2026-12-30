package com.fabbid.auction.lifecycle.service.impl;

import static com.fabbid.auction.common.exception.ApiException.*;
import static com.fabbid.auction.common.util.ApiPayload.map;
import static com.fabbid.auction.common.util.RequestValidation.uuid;

import com.fabbid.auction.bidding.entity.AuctionParticipant;
import com.fabbid.auction.bidding.entity.AuctionParticipantId;
import com.fabbid.auction.bidding.repository.AuctionParticipantRepository;
import com.fabbid.auction.common.exception.ApiException;
import com.fabbid.auction.common.feign.ProcurementClient;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.common.security.CompanyAccessPolicy;
import com.fabbid.auction.lifecycle.dto.mapper.AuctionStatusHistoryMapper;
import com.fabbid.auction.lifecycle.entity.Auction;
import com.fabbid.auction.lifecycle.repository.AuctionRepository;
import com.fabbid.auction.lifecycle.repository.AuctionStatusHistoryRepository;
import com.fabbid.auction.lifecycle.service.AuctionStatusHistoryService;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AuctionStatusHistoryServiceImpl implements AuctionStatusHistoryService {
  private final TransactionTemplate transactionTemplate;
  private final AuctionStatusHistoryRepository auctionStatusHistoryRepository;

  private final AuctionRepository auctionRepository;
  private final CompanyAccessPolicy companyAccess;
  private final AuctionParticipantRepository auctionParticipantRepository;
  private final ProcurementClient procurementClient;

  public AuctionStatusHistoryServiceImpl(TransactionTemplate transactionTemplate,
      AuctionStatusHistoryRepository auctionStatusHistoryRepository,
      AuctionRepository auctionRepository,
      CompanyAccessPolicy companyAccess,
      AuctionParticipantRepository auctionParticipantRepository,
      ProcurementClient procurementClient) {
    this.transactionTemplate = transactionTemplate;
    this.auctionStatusHistoryRepository = auctionStatusHistoryRepository;
    this.auctionRepository = auctionRepository;
    this.companyAccess = companyAccess;
    this.auctionParticipantRepository = auctionParticipantRepository;
    this.procurementClient = procurementClient;
  }

  public Map<String, Object> history(UUID id) {
    Actor actor = auth("BUYER", "SUPPLIER", "ADMIN");
    Auction a = auction(id);
    visible(actor, a, rfq(a.rfqId));
    return transactionTemplate.execute(
        tx -> map("content", AuctionStatusHistoryMapper.toMaps(auctionStatusHistoryRepository.findAllByAuctionId(id))));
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

  private Map<String, Object> rfq(UUID id) {
    return procurementClient.rfqSnapshot(id);
  }

  private void visible(Actor actor, Auction a, Map<String, Object> r) {
    if (actor.is("ADMIN")) return;
    if (actor.is("BUYER") && Objects.equals(actor.id(), uuid(r, "buyerCompanyId"))) return;
    if (actor.is("SUPPLIER") && transactionTemplate.execute(tx -> member(a.id, actor.id()) != null))
      return;
    throw notFound();
  }
}
