package com.fabbid.procurement.common.config;

import com.fabbid.procurement.common.persistence.DbRules;
import jakarta.persistence.*;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.EclipseLinkJpaVendorAdapter;
import org.springframework.transaction.*;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@EnableTransactionManagement
public class JpaConfig {
  @Bean
  DataSource dataSource(
      @Value("${fabbid.database-url}") String url,
      @Value("${fabbid.database-user}") String user,
      @Value("${fabbid.database-password}") String password) {
    DriverManagerDataSource ds = new DriverManagerDataSource(url, user, password);
    ds.setDriverClassName("org.h2.Driver");
    return ds;
  }

  @Bean
  LocalContainerEntityManagerFactoryBean entityManagerFactory(
      DataSource ds) {
    LocalContainerEntityManagerFactoryBean f = new LocalContainerEntityManagerFactoryBean();
    f.setDataSource(ds);
    f.setPersistenceUnitName("fabbid-procurement");
    f.setPackagesToScan("com.fabbid.procurement");
    f.setJpaVendorAdapter(new EclipseLinkJpaVendorAdapter());
    Map<String, Object> p = new HashMap<>();
    p.put("eclipselink.target-database", "org.eclipse.persistence.platform.database.H2Platform");
    p.put("eclipselink.weaving", "false");
    p.put("eclipselink.cache.shared.default", "false");
    String[] tables = {
        "rfqs",
        "rfq_items",
        "rfq_documents",
        "rfq_status_history",
        "quotations",
        "quotation_items"
    };
    JdbcTemplate jdbc = new JdbcTemplate(ds);
    int present = 0;
    for (String table : tables)
      present +=
          jdbc.queryForObject(
              "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'public' AND"
                  + " TABLE_NAME = ?",
              Integer.class,
              table);
    if (present != 0 && present != tables.length)
      throw new IllegalStateException(
          "Incomplete existing schema for procurement; restore or inspect the database");
    p.put("eclipselink.ddl-generation", present == 0 ? "create-tables" : "none");
    p.put("eclipselink.ddl-generation.output-mode", "database");
    p.put("eclipselink.logging.level", "WARNING");
    f.setJpaPropertyMap(p);
    return f;
  }

  @Bean
  PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
    return new JpaTransactionManager(emf);
  }

  @Bean
  TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
    return new TransactionTemplate(transactionManager);
  }

  // EclipseLink creates tables; entity annotations also define checks and cross-service foreign keys.
  @Bean
  ApplicationRunner verifyConstraints(EntityManagerFactory emf, DataSource ds) {
    return args -> {
      JdbcTemplate jdbc = new JdbcTemplate(ds);
      for (var type : emf.getMetamodel().getEntities()) {
        Class<?> c = type.getJavaType();
        Table table = c.getAnnotation(Table.class);
        if (table == null) continue;
        for (var field : c.getDeclaredFields()) {
          Column col = field.getAnnotation(Column.class);
          if (col != null && !col.nullable() && !field.isAnnotationPresent(Id.class))
            jdbc.execute(
                "ALTER TABLE " + table.name() + " ALTER COLUMN " + col.name() + " SET NOT NULL");
        }
        for (UniqueConstraint u : table.uniqueConstraints())
          jdbc.execute(
              "ALTER TABLE "
                  + table.name()
                  + " ADD CONSTRAINT IF NOT EXISTS "
                  + u.name()
                  + " UNIQUE ("
                  + String.join(",", u.columnNames())
                  + ")");
        for (Index ix : table.indexes())
          jdbc.execute(
              "CREATE INDEX IF NOT EXISTS "
                  + ix.name()
                  + " ON "
                  + table.name()
                  + " ("
                  + ix.columnList()
                  + ")");
        DbRules r = c.getAnnotation(DbRules.class);
        if (r != null) {
          int i = 0;
          for (String rule : r.value())
            jdbc.execute(
                "ALTER TABLE "
                    + table.name()
                    + " ADD CONSTRAINT IF NOT EXISTS ck_"
                    + table.name()
                    + "_"
                    + (++i)
                    + " "
                    + rule);
        }
      }
    };
  }
}
