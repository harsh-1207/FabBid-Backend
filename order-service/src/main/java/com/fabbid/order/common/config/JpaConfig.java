package com.fabbid.order.common.config;

import com.fabbid.order.common.persistence.DbRules;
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
      @Value("${fabbid.database-password}") String password,
      @Value("${fabbid.database-schema}") String schema) {
    DriverManagerDataSource ds = new DriverManagerDataSource(url, user, password);
    ds.setDriverClassName("org.postgresql.Driver");
    if (!url.startsWith("jdbc:postgresql:")) throw new IllegalArgumentException("PostgreSQL JDBC URL required");
    if (!schema.matches("[a-z_][a-z0-9_]*")) throw new IllegalArgumentException("Invalid DB_SCHEMA");
    Properties properties = new Properties();
    properties.setProperty("currentSchema", schema);
    // Let PostgreSQL infer UUID types for nullable EclipseLink parameters.
    properties.setProperty("stringtype", "unspecified");
    ds.setConnectionProperties(properties);
    String actualSchema = new JdbcTemplate(ds).queryForObject("SELECT current_schema()", String.class);
    if (!schema.equals(actualSchema)) throw new IllegalStateException("Configured DB_SCHEMA does not exist or is not accessible");
    return ds;
  }

  @Bean
  LocalContainerEntityManagerFactoryBean entityManagerFactory(
      DataSource ds) {
    LocalContainerEntityManagerFactoryBean f = new LocalContainerEntityManagerFactoryBean();
    f.setDataSource(ds);
    f.setPersistenceUnitName("fabbid-order");
    f.setPackagesToScan("com.fabbid.order");
    f.setJpaVendorAdapter(new EclipseLinkJpaVendorAdapter());
    Map<String, Object> p = new HashMap<>();
    p.put("eclipselink.target-database", "org.eclipse.persistence.platform.database.PostgreSQLPlatform");
    p.put("eclipselink.weaving", "false");
    p.put("eclipselink.cache.shared.default", "false");
    String[] tables = {
        "purchase_orders",
        "po_items",
        "order_status_history",
        "production_tracking",
        "supplier_feedback"
    };
    JdbcTemplate jdbc = new JdbcTemplate(ds);
    int present = 0;
    for (String table : tables)
      present +=
          jdbc.queryForObject(
              "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = current_schema() AND"
                  + " TABLE_NAME = ?",
              Integer.class,
              table);
    if (present != 0 && present != tables.length)
      throw new IllegalStateException(
          "Incomplete existing schema for order; restore or inspect the database");
    if (present == tables.length) {
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_proof BYTEA");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_reference VARCHAR(100)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_filename VARCHAR(255)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_content_type VARCHAR(50)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_status VARCHAR(16)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_submitted_at TIMESTAMP WITH TIME ZONE");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_verified_at TIMESTAMP WITH TIME ZONE");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_payment_rejection_reason VARCHAR(1000)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS advance_invoice_generated_at TIMESTAMP WITH TIME ZONE");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_proof BYTEA");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_reference VARCHAR(100)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_filename VARCHAR(255)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_content_type VARCHAR(50)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_status VARCHAR(16)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_submitted_at TIMESTAMP WITH TIME ZONE");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_verified_at TIMESTAMP WITH TIME ZONE");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_payment_rejection_reason VARCHAR(1000)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS final_invoice_generated_at TIMESTAMP WITH TIME ZONE");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS invoice_buyer_name VARCHAR(255)");
      jdbc.execute("ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS invoice_supplier_name VARCHAR(255)");

    }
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
  @org.springframework.core.annotation.Order(0)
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
          addConstraint(jdbc, table.name(), u.name(), "UNIQUE (" + String.join(",", u.columnNames()) + ")");
        for (Index ix : table.indexes())
          jdbc.execute(
              "CREATE INDEX IF NOT EXISTS "
                  + ix.name()
                  + " ON "
                  + table.name()
                  + " ("
                  + ix.columnList()
                  + ")");
      }
      for (var type : emf.getMetamodel().getEntities()) {
        Class<?> c = type.getJavaType();
        Table table = c.getAnnotation(Table.class);
        if (table == null) continue;
        DbRules r = c.getAnnotation(DbRules.class);
        if (r != null) {
          int i = 0;
          for (String rule : r.value())
            addConstraint(jdbc, table.name(), "ck_" + table.name() + "_" + (++i), rule);
        }
      }
    };
  }

  private static void addConstraint(JdbcTemplate jdbc, String table, String name, String rule) {
    Boolean exists = jdbc.queryForObject(
        "SELECT EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = to_regclass(?) AND conname = ?)",
        Boolean.class, table, name);
    if (!Boolean.TRUE.equals(exists))
      jdbc.execute("ALTER TABLE " + table + " ADD CONSTRAINT " + name + " " + rule);
  }
}
