package com.fabbid.auction.bidding.service.impl;
import java.math.BigDecimal;
import java.math.RoundingMode;
public final class BidRange {
  private BidRange() {}
  public static BigDecimal minimum(BigDecimal best) { return best.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.CEILING); }
  public static BigDecimal maximum(BigDecimal best) { return best.multiply(new BigDecimal("0.995")).setScale(2, RoundingMode.FLOOR); }
  public static boolean accepts(BigDecimal best, BigDecimal bid) { return bid.signum() > 0 && bid.compareTo(minimum(best)) >= 0 && bid.compareTo(maximum(best)) <= 0; }
}
