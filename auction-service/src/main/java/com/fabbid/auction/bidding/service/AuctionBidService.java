package com.fabbid.auction.bidding.service;

import static com.fabbid.auction.common.exception.ApiException.*;

import com.fabbid.auction.bidding.dto.request.BidRequest;
import com.fabbid.auction.bidding.dto.response.AuctionOffer;
import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.lifecycle.entity.Auction;
import java.math.*;
import java.time.*;
import java.util.*;

public interface AuctionBidService {
  Map<String, Object> bid(UUID id, BidRequest request);

  Map<String, Object> bidFor(Actor actor, UUID id, Map<String, Object> b);

  Map<String, Object> bidHistory(UUID id);

  void event(UUID id, String type);

  List<AuctionOffer> ranking(UUID auction, List<Map<String, Object>> qs);

  Map<String, Object> resultData(Auction a, List<Map<String, Object>> qs);

  Map<String, Object> standing(
      Auction a, List<AuctionOffer> offers, Actor actor, Map<UUID, String> names);
}
