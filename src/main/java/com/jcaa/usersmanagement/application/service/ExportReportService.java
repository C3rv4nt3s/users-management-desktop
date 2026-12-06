package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.domain.exception.UnsupportedExportFormatException;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Contexto del patrón Strategy: recibe todas las estrategias de exportación disponibles, elige la
 * que corresponde al formato pedido y le delega la escritura del archivo.
 */
public final class ExportReportService implements ExportReportUseCase {

  private static final DateTimeFormatter FILE_TIMESTAMP =
      DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

  private final Map<ExportFormat, ReportExporterPort> exporters = new EnumMap<>(ExportFormat.class);
  private final Path outputDirectory;
  private final Validator validator;
  private final Clock clock;

  public ExportReportService(
      final List<ReportExporterPort> availableExporters,
      final Path outputDirectory,
      final Validator validator,
      final Clock clock) {
    for (final ReportExporterPort exporter : availableExporters) {
      if (exporters.put(exporter.format(), exporter) != null) {
        throw new IllegalArgumentException("Duplicated exporter for format " + exporter.format());
      }
    }
    this.outputDirectory = outputDirectory;
    this.validator = validator;
    this.clock = clock;
  }

  @Override
  public ExportedReportModel execute(final ExportReportCommand command) {
    validateCommand(command);

    final ExportFormat format = ExportFormat.from(command.format());
    final ReportExporterPort exporter = exporters.get(format);
    if (exporter == null) {
      throw UnsupportedExportFormatException.becauseFormatIsUnknown(command.format());
    }

    final QueryResultModel result = command.result();
    final LocalDateTime generatedAt = LocalDateTime.now(clock);
    final Path targetFile = outputDirectory.resolve(buildFileName(result, format, generatedAt));
    final Path file = exporter.export(result, targetFile);
    return new ExportedReportModel(result.getQuery(), format, result.recordCount(), file, generatedAt);
  }

  private static String buildFileName(
      final QueryResultModel result, final ExportFormat format, final LocalDateTime generatedAt) {
    return String.format(
        "consulta-%02d-%s.%s",
        result.getQuery().number(),
        FILE_TIMESTAMP.format(generatedAt),
        format.extension());
  }

  private void validateCommand(final ExportReportCommand command) {
    final Set<ConstraintViolation<ExportReportCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
