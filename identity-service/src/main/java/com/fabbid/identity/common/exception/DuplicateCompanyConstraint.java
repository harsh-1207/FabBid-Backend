package com.fabbid.identity.common.exception;

import org.postgresql.util.PSQLException;

final class DuplicateCompanyConstraint {
  private DuplicateCompanyConstraint() {}
  static String duplicate(Throwable error) {
    var seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Throwable, Boolean>());
    for (Throwable cause = error; cause != null && seen.add(cause); cause = cause.getCause()) {
      if (cause instanceof PSQLException sql && "23505".equals(sql.getSQLState()) && sql.getServerErrorMessage() != null) {
        String name = sql.getServerErrorMessage().getConstraint();
        if ("uq_companies_0".equalsIgnoreCase(name)) return "GST number already exists";
        if ("uq_companies_1".equalsIgnoreCase(name)) return "Registration number already exists";
        if ("uq_companies_2".equalsIgnoreCase(name)) return "Email already registered";
      }
    }
    return null;
  }
  static String message(Throwable error) {
    String message = duplicate(error);
    return message == null ? "Concurrent update or database constraint violation" : message;
  }
}
