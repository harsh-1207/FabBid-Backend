package com.fabbid.order.fulfillment.scheduler;

import com.fabbid.order.fulfillment.service.FulfillmentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderExpiryScheduler {
  private final FulfillmentService service;

  public OrderExpiryScheduler(FulfillmentService service) {
    this.service = service;
  }

  @Scheduled(fixedDelay = 1000)
  public void run() {
    service.expire();
  }
}
