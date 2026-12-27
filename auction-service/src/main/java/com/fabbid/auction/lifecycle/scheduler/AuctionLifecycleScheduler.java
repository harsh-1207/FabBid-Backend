package com.fabbid.auction.lifecycle.scheduler;

import com.fabbid.auction.lifecycle.service.AuctionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuctionLifecycleScheduler {
  private final AuctionService service;

  public AuctionLifecycleScheduler(AuctionService service) {
    this.service = service;
  }

  @Scheduled(fixedDelay = 1000)
  public void run() {
    service.tick();
  }
}
