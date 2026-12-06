package com.jcaa.usersmanagement.domain.exception;

public final class ProvinceNotFoundException extends DomainException {

  private static final String MESSAGE_BY_ID = "The province with id '%s' was not found.";

  private ProvinceNotFoundException(final String message) {
    super(message);
  }

  public static ProvinceNotFoundException becauseIdWasNotFound(final String provinceId) {
    return new ProvinceNotFoundException(String.format(MESSAGE_BY_ID, provinceId));
  }
}
