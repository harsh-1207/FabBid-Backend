package com.fabbid.procurement;

import com.fabbid.procurement.common.config.JpaConfig;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
    scanBasePackages = "com.fabbid.procurement",
    exclude = {
      org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
      org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class
    })
@EnableScheduling
@EnableFeignClients(basePackages = "com.fabbid.procurement")
@Import(JpaConfig.class)
@EnableJpaRepositories(
    basePackages = "com.fabbid.procurement")
public class ProcurementServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(ProcurementServiceApplication.class, args);
  }
}
