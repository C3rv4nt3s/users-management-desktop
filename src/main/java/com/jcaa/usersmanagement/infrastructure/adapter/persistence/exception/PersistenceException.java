package com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception;

public final class PersistenceException extends RuntimeException {

  private static final String MESSAGE_SAVE = "Failed to save user with ID: '%s'.";
  private static final String MESSAGE_UPDATE = "Failed to update user with ID: '%s'.";
  private static final String MESSAGE_FIND = "Failed to find user with ID: '%s'.";
  private static final String MESSAGE_EMAIL = "Failed to find user with email: '%s'.";
  private static final String MESSAGE_ALL = "Failed to retrieve all users.";
  private static final String MESSAGE_DELETE = "Failed to delete user with ID: '%s'.";
  private static final String MESSAGE_CONNECTION = "Could not establish database connection.";

  private PersistenceException(final String message, final Throwable cause) {
    super(message, cause);
  }

  private static final String MESSAGE_PROVINCE_SAVE = "Failed to save province with ID: '%s'.";
  private static final String MESSAGE_PROVINCE_UPDATE = "Failed to update province with ID: '%s'.";
  private static final String MESSAGE_PROVINCE_FIND = "Failed to find province with ID: '%s'.";
  private static final String MESSAGE_PROVINCE_ALL = "Failed to retrieve all provinces.";
  private static final String MESSAGE_PROVINCE_DELETE = "Failed to delete province with ID: '%s'.";

  private static final String MESSAGE_CENSUS_QUERY =
      "Census query #%d could not be executed: the database did not respond or rejected the query.";

  public static PersistenceException becauseSaveFailed(final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_SAVE, userId), cause);
  }

  public static PersistenceException becauseUpdateFailed(
      final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_UPDATE, userId), cause);
  }

  public static PersistenceException becauseFindByIdFailed(
      final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_FIND, userId), cause);
  }

  public static PersistenceException becauseFindByEmailFailed(
      final String email, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_EMAIL, email), cause);
  }

  public static PersistenceException becauseFindAllFailed(final Throwable cause) {
    return new PersistenceException(MESSAGE_ALL, cause);
  }

  public static PersistenceException becauseDeleteFailed(
      final String userId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_DELETE, userId), cause);
  }

  public static PersistenceException becauseConnectionFailed(final Throwable cause) {
    return new PersistenceException(MESSAGE_CONNECTION, cause);
  }

  public static PersistenceException becauseProvinceSaveFailed(
      final String provinceId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_PROVINCE_SAVE, provinceId), cause);
  }

  public static PersistenceException becauseProvinceUpdateFailed(
      final String provinceId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_PROVINCE_UPDATE, provinceId), cause);
  }

  public static PersistenceException becauseProvinceFindByIdFailed(
      final String provinceId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_PROVINCE_FIND, provinceId), cause);
  }

  public static PersistenceException becauseProvinceFindAllFailed(final Throwable cause) {
    return new PersistenceException(MESSAGE_PROVINCE_ALL, cause);
  }

  public static PersistenceException becauseProvinceDeleteFailed(
      final String provinceId, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_PROVINCE_DELETE, provinceId), cause);
  }

  public static PersistenceException becauseCensusQueryFailed(
      final int queryNumber, final Throwable cause) {
    return new PersistenceException(String.format(MESSAGE_CENSUS_QUERY, queryNumber), cause);
  }
}
