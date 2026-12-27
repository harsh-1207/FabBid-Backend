package com.fabbid.auction.lifecycle.repository;

import com.fabbid.auction.lifecycle.entity.Auction;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuctionRepository extends JpaRepository<Auction, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from Auction e where e.id = :id")
  Optional<Auction> findLockedById(@org.springframework.data.repository.query.Param("id") UUID id);

  Auction findFirstByRfqId(UUID rfqId);
}
