package com.fabbid.order.common.exception;

public class ForbiddenException extends ApiException {
  public ForbiddenException(String message) {
    super(403, message);
  }
}
