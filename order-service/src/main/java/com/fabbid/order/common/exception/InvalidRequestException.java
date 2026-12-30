package com.fabbid.order.common.exception;

public class InvalidRequestException extends ApiException {
  public InvalidRequestException(String message) {
    super(400, message);
  }
}
