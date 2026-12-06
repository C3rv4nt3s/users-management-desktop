package com.jcaa.usersmanagement.domain.exception;

public final class ReportExportException extends DomainException {

  private static final String MESSAGE_WRITE = "The report file '%s' could not be written: %s";

  private ReportExportException(final String message) {
    super(message);
  }

  public static ReportExportException becauseFileCouldNotBeWritten(
      final String filePath, final String reason) {
    return new ReportExportException(String.format(MESSAGE_WRITE, filePath, reason));
  }
}
