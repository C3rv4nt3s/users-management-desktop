package com.jcaa.usersmanagement.domain.exception;

public final class InvalidQueryFilterException extends DomainException {

  private static final String MESSAGE_MISSING = "The filter '%s' is required for this query.";
  private static final String MESSAGE_MUNICIPALITY = "'%s' is not a valid municipality code: it must have 5 digits (e.g. 13034).";
  private static final String MESSAGE_DATE = "'%s' is not a valid date: use the format YYYY-MM-DD (e.g. 2026-11-15).";
  private static final String MESSAGE_TOO_LONG = "The filter '%s' cannot have more than %d characters.";

  private InvalidQueryFilterException(final String message) {
    super(message);
  }

  public static InvalidQueryFilterException becauseRequiredFilterIsMissing(final String filterName) {
    return new InvalidQueryFilterException(String.format(MESSAGE_MISSING, filterName));
  }

  public static InvalidQueryFilterException becauseMunicipalityCodeIsInvalid(final String value) {
    return new InvalidQueryFilterException(String.format(MESSAGE_MUNICIPALITY, value));
  }

  public static InvalidQueryFilterException becauseDateIsInvalid(final String value) {
    return new InvalidQueryFilterException(String.format(MESSAGE_DATE, value));
  }

  public static InvalidQueryFilterException becauseValueIsTooLong(
      final String filterName, final int maximumLength) {
    return new InvalidQueryFilterException(String.format(MESSAGE_TOO_LONG, filterName, maximumLength));
  }
}
