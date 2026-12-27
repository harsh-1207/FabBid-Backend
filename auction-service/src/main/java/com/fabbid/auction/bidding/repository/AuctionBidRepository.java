package com.fabbid.auction.bidding.repository;

import com.fabbid.auction.bidding.entity.AuctionBid;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuctionBidRepository extends JpaRepository<AuctionBid, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from AuctionBid e where e.id = :id")
  Optional<AuctionBid> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<AuctionBid> findAllByAuctionId(UUID auctionId);

  AuctionBid findFirstByAuctionIdAndIdempotencyKey(UUID auctionId, String idempotencyKey);
}
