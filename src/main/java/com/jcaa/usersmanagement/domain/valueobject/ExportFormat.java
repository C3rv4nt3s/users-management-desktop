package com.jcaa.usersmanagement.domain.valueobject;

import com.jcaa.usersmanagement.domain.exception.UnsupportedExportFormatException;
import java.util.Locale;

/** Formatos en los que se puede exportar el resultado de una consulta. */
public enum ExportFormat {
  JSON("json", "JSON"),
  EXCEL("xlsx", "Excel"),
  PDF("pdf", "PDF");

  private final String extension;
  private final String displayName;

  ExportFormat(final String extension, final String displayName) {
    this.extension = extension;
    this.displayName = displayName;
  }

  public String extension() {
    return extension;
  }

  public String displayName() {
    return displayName;
  }

  /** Acepta "json", "excel", "xlsx" o "pdf" (sin importar mayúsculas). */
  public static ExportFormat from(final String value) {
    final String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    return switch (normalized) {
      case "json" -> JSON;
      case "excel", "xlsx" -> EXCEL;
      case "pdf" -> PDF;
      default -> throw UnsupportedExportFormatException.becauseFormatIsUnknown(value);
    };
  }
}
