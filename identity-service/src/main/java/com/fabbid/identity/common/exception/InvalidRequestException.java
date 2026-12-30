package com.fabbid.identity.common.exception;

public class InvalidRequestException extends ApiException {
  public InvalidRequestException(String message) {
    super(400, message);
  }
}
