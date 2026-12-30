package com.fabbid.auction.bidding.repository;

import com.fabbid.auction.bidding.entity.AuctionParticipant;
import com.fabbid.auction.bidding.entity.AuctionParticipantId;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuctionParticipantRepository
    extends JpaRepository<AuctionParticipant, AuctionParticipantId> {
  List<AuctionParticipant> findAllByAuctionId(UUID auctionId);
}
