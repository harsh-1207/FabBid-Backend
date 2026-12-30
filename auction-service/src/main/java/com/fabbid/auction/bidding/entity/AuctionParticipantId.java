package com.fabbid.auction.bidding.entity;

import java.util.*;

public class AuctionParticipantId implements java.io.Serializable {
  public UUID auctionId;
  public UUID supplierCompanyId;

  public AuctionParticipantId() {}

  public AuctionParticipantId(UUID a, UUID s) {
    auctionId = a;
    supplierCompanyId = s;
  }

  public boolean equals(Object o) {
    return o instanceof AuctionParticipantId k
        && Objects.equals(auctionId, k.auctionId)
        && Objects.equals(supplierCompanyId, k.supplierCompanyId);
  }

  public int hashCode() {
    return Objects.hash(auctionId, supplierCompanyId);
  }
}
