package com.jcaa.usersmanagement.domain.exception;

public final class CensusQueryNotFoundException extends DomainException {

  private static final String MESSAGE_NUMBER = "There is no census query with number %d.";

  private CensusQueryNotFoundException(final String message) {
    super(message);
  }

  public static CensusQueryNotFoundException becauseNumberDoesNotExist(final int number) {
    return new CensusQueryNotFoundException(String.format(MESSAGE_NUMBER, number));
  }
}
