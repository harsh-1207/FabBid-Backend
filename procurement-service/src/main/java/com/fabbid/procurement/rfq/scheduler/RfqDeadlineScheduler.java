package com.fabbid.procurement.rfq.scheduler;

import com.fabbid.procurement.rfq.service.RfqService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RfqDeadlineScheduler {
  private final RfqService service;

  public RfqDeadlineScheduler(RfqService service) {
    this.service = service;
  }

  @Scheduled(fixedDelay = 1000)
  public void run() {
    service.closeDue();
  }
}
