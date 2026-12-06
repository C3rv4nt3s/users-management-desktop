package com.jcaa.usersmanagement.domain.exception;

public final class UnsupportedExportFormatException extends DomainException {

  private static final String MESSAGE_FORMAT = "'%s' is not a supported export format. Use json, excel or pdf.";

  private UnsupportedExportFormatException(final String message) {
    super(message);
  }

  public static UnsupportedExportFormatException becauseFormatIsUnknown(final String format) {
    return new UnsupportedExportFormatException(String.format(MESSAGE_FORMAT, format));
  }
}
