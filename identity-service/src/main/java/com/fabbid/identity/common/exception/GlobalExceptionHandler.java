package com.fabbid.identity.common.exception;

import static com.fabbid.identity.common.util.ApiPayload.map;
import static com.fabbid.identity.common.util.BusinessValues.now;

import jakarta.persistence.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ApiException.class)
  ResponseEntity<?> api(ApiException e, HttpServletRequest r) {
    return response(e.status, e.getMessage(), r);
  }

  @ExceptionHandler({
    org.springframework.web.bind.MethodArgumentNotValidException.class,
    jakarta.validation.ConstraintViolationException.class,
    IllegalArgumentException.class,
    org.springframework.http.converter.HttpMessageNotReadableException.class,
    org.springframework.web.bind.MissingServletRequestParameterException.class,
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class
  })
  ResponseEntity<?> bad(Exception e, HttpServletRequest r) {
    return response(400, "Invalid request", r);
  }

  @ExceptionHandler({
    DataIntegrityViolationException.class,
    OptimisticLockException.class,
    PessimisticLockException.class,
    RollbackException.class,
    org.springframework.transaction.TransactionSystemException.class
  })
  ResponseEntity<?> conflict(Exception e, HttpServletRequest r) {
    return response(409, DuplicateCompanyConstraint.message(e), r);
  }

  @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
  ResponseEntity<?> denied(Exception e, HttpServletRequest r) {
    return response(403, "Forbidden", r);
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  ResponseEntity<?> file(Exception e, HttpServletRequest r) {
    return response(413, "File exceeds limit", r);
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<?> unknown(Exception e, HttpServletRequest r) {
    String duplicate = DuplicateCompanyConstraint.duplicate(e);
    if (duplicate != null) return response(409, duplicate, r);
    org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class)
        .error("Request failed: {}", r.getRequestURI(), e);
    return response(500, "Internal server error", r);
  }

  private ResponseEntity<?> response(int status, String msg, HttpServletRequest r) {
    return ResponseEntity.status(status)
        .body(
            map(
                "timestamp",
                now(),
                "status",
                status,
                "code",
                HttpStatus.valueOf(status).name(),
                "message",
                msg,
                "path",
                r.getRequestURI(),
                "correlationId",
                r.getHeader("X-Correlation-Id"),
                "fieldErrors",
                java.util.List.of()));
  }
}
