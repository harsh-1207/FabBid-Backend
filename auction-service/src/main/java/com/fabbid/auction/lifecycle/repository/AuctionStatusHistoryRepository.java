package com.fabbid.auction.lifecycle.repository;

import com.fabbid.auction.lifecycle.entity.AuctionStatusHistory;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuctionStatusHistoryRepository extends JpaRepository<AuctionStatusHistory, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query(
      "select e from AuctionStatusHistory e where e.id = :id")
  Optional<AuctionStatusHistory> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<AuctionStatusHistory> findAllByAuctionId(UUID auctionId);
}
