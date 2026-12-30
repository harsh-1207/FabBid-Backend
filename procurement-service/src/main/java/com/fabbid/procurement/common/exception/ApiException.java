package com.fabbid.procurement.common.exception;

public class ApiException extends RuntimeException {
  public final int status;

  public ApiException(int status, String message) {
    super(message);
    this.status = status;
  }

  public static ApiException bad(String m) {
    return new InvalidRequestException(m);
  }

  public static ApiException conflict(String m) {
    return new BusinessConflictException(m);
  }

  public static ApiException forbidden() {
    return new ForbiddenException("Forbidden");
  }

  public static ApiException notFound() {
    return new ResourceNotFoundException("Resource not found");
  }

  public static void require(boolean ok, String m) {
    if (!ok) throw bad(m);
  }

  public static void state(boolean ok, String m) {
    if (!ok) throw conflict(m);
  }
}
