package com.fabbid.identity.common.exception;

public class BusinessConflictException extends ApiException {
  public BusinessConflictException(String message) {
    super(409, message);
  }
}
