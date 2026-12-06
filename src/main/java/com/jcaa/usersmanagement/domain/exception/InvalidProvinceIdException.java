package com.jcaa.usersmanagement.domain.exception;

public final class InvalidProvinceIdException extends DomainException {

  private static final String MESSAGE_EMPTY = "The province id must not be empty.";
  private static final String MESSAGE_INVALID_FORMAT = "The province id must be a 2-digit code (e.g. 13).";

  private InvalidProvinceIdException(final String message) {
    super(message);
  }

  public static InvalidProvinceIdException becauseValueIsEmpty() {
    return new InvalidProvinceIdException(MESSAGE_EMPTY);
  }

  public static InvalidProvinceIdException becauseFormatIsInvalid() {
    return new InvalidProvinceIdException(MESSAGE_INVALID_FORMAT);
  }
}
