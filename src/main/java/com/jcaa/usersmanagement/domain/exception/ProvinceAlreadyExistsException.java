package com.jcaa.usersmanagement.domain.exception;

public final class ProvinceAlreadyExistsException extends DomainException {

  private static final String MESSAGE_ID_EXISTS = "A province with id '%s' already exists.";

  private ProvinceAlreadyExistsException(final String message) {
    super(message);
  }

  public static ProvinceAlreadyExistsException becauseIdAlreadyExists(final String provinceId) {
    return new ProvinceAlreadyExistsException(String.format(MESSAGE_ID_EXISTS, provinceId));
  }
}
