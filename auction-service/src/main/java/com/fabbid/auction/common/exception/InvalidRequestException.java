package com.fabbid.auction.common.exception;

public class InvalidRequestException extends ApiException {
  public InvalidRequestException(String message) {
    super(400, message);
  }
}
