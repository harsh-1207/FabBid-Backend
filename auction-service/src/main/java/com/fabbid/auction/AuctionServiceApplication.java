package com.fabbid.auction;

import com.fabbid.auction.common.config.JpaConfig;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
    scanBasePackages = "com.fabbid.auction",
    exclude = {
      org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
      org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class
    })
@EnableScheduling
@EnableFeignClients(basePackages = "com.fabbid.auction")
@Import(JpaConfig.class)
@EnableJpaRepositories(
    basePackages = "com.fabbid.auction")
public class AuctionServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(AuctionServiceApplication.class, args);
  }
}
