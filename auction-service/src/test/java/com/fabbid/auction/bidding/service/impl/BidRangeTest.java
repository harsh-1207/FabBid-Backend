package com.fabbid.auction.bidding.service.impl;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BidRangeTest {
 @Test void inclusiveBounds(){var best=new BigDecimal("5000000");assertTrue(BidRange.accepts(best,new BigDecimal("4750000")));assertTrue(BidRange.accepts(best,new BigDecimal("4975000")));}
 @Test void rejectsOutside(){var best=new BigDecimal("5000000");assertFalse(BidRange.accepts(best,new BigDecimal("4749999.99")));assertFalse(BidRange.accepts(best,new BigDecimal("4975000.01")));}
 @Test void tinyBidCannotSkip(){assertFalse(BidRange.accepts(new BigDecimal("0.01"),new BigDecimal("0.01")));}
}
