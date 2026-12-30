package com.fabbid.identity.common.config;

import static com.fabbid.identity.common.exception.ApiException.*;

import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import java.util.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class AdminInitializer {
  private final TransactionTemplate transactionTemplate;
  private final CompanyRepository companyRepository;
  private final PasswordEncoder passwords;

  public AdminInitializer(
      TransactionTemplate transactionTemplate,
      CompanyRepository companyRepository,
      PasswordEncoder passwords) {
    this.transactionTemplate = transactionTemplate;
    this.companyRepository = companyRepository;
    this.passwords = passwords;
  }

  @Bean
  public ApplicationRunner seedAdmin() {
    return args ->
        transactionTemplate.executeWithoutResult(
            tx -> {
              String email =
                  System.getenv()
                      .getOrDefault("DEV_ADMIN_EMAIL", "admin@fabbid.local")
                      .trim()
                      .toLowerCase(Locale.ROOT);
              if (companyRepository.findFirstByCompanyRole(CompanyRole.ADMIN) == null) {
                state(
                    companyRepository.findFirstByEmail(email) == null,
                    "Admin email already in use");
                Company c = new Company();
                c.companyName = "FabBid Administrator";
                c.email = email;
                c.passwordHash =
                    passwords.encode(
                        System.getenv().getOrDefault("DEV_ADMIN_PASSWORD", "FabBidAdmin@2026"));
                c.companyRole = CompanyRole.ADMIN;
                c.verificationStatus = VerificationStatus.APPROVED;
                companyRepository.save(c);
              }
            });
  }
}
