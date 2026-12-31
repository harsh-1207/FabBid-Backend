package com.fabbid.identity.common.exception;
import org.junit.jupiter.api.*;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class DuplicateCompanyConstraintTest {
  private PSQLException sql(String code,String constraint) { var e=mock(PSQLException.class);var detail=mock(ServerErrorMessage.class);when(e.getSQLState()).thenReturn(code);when(e.getServerErrorMessage()).thenReturn(detail);when(detail.getConstraint()).thenReturn(constraint);return e; }
  @Test void gstRace() { assertEquals("GST number already exists",DuplicateCompanyConstraint.duplicate(new RuntimeException(sql("23505","uq_companies_0")))); }
  @Test void registrationRace() { assertEquals("Registration number already exists",DuplicateCompanyConstraint.duplicate(new RuntimeException(sql("23505","uq_companies_1")))); }
  @Test void emailRace() { assertEquals("Email already registered",DuplicateCompanyConstraint.duplicate(sql("23505","uq_companies_2"))); }
  @Test void unrelatedUniqueViolation() { assertNull(DuplicateCompanyConstraint.duplicate(sql("23505","uq_other"))); }
  @Test void notUniqueViolation() { assertNull(DuplicateCompanyConstraint.duplicate(sql("23503","uq_companies_0"))); }
  @Test void nestedCause() { assertEquals("GST number already exists",DuplicateCompanyConstraint.message(new RuntimeException(new RuntimeException(sql("23505","uq_companies_0"))))); }
}
