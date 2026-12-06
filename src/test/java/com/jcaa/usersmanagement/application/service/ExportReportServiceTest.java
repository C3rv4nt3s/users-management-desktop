package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.domain.exception.UnsupportedExportFormatException;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests del contexto Strategy: elige el exportador según el formato y arma el nombre del archivo. */
@DisplayName("ExportReportService")
@ExtendWith(MockitoExtension.class)
class ExportReportServiceTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-11-15T10:30:00Z"), ZoneOffset.UTC);
  private static final Path OUTPUT = Path.of("reports");
  private static final QueryResultModel RESULT =
      new QueryResultModel(
          CensusQuery.PEOPLE_OF_MUNICIPALITY,
          Map.of("codigo_municipio", "13034"),
          List.of("id_persona", "nombres"),
          List.of(List.of("P001", "Ana"), List.of("P003", "Lucía")),
          LocalDateTime.of(2026, 11, 15, 10, 29));

  @Mock private ReportExporterPort jsonExporter;
  @Mock private ReportExporterPort pdfExporter;

  private Validator validator;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      validator = validatorFactory.getValidator();
    }
  }

  private ExportReportService serviceWith(final ReportExporterPort... exporters) {
    return new ExportReportService(List.of(exporters), OUTPUT, validator, CLOCK);
  }

  @Test
  @DisplayName("execute() delega en la estrategia del formato pedido y devuelve los datos del reporte")
  void shouldDelegateToTheStrategyOfTheRequestedFormat() {
    when(jsonExporter.format()).thenReturn(ExportFormat.JSON);
    when(pdfExporter.format()).thenReturn(ExportFormat.PDF);
    final Path expectedFile = OUTPUT.resolve("consulta-13-20261115-103000.pdf");
    when(pdfExporter.export(any(), any())).thenReturn(expectedFile);
    final ExportReportService service = serviceWith(jsonExporter, pdfExporter);

    final ExportedReportModel report = service.execute(new ExportReportCommand(RESULT, "pdf"));

    verify(pdfExporter).export(eq(RESULT), eq(expectedFile));
    verify(jsonExporter, never()).export(any(), any());
    assertAll(
        () -> assertEquals(ExportFormat.PDF, report.getFormat()),
        () -> assertEquals(2, report.getRecordCount()),
        () -> assertEquals("consulta-13-20261115-103000.pdf", report.fileName()),
        () -> assertEquals(LocalDateTime.of(2026, 11, 15, 10, 30), report.getGeneratedAt()));
  }

  @Test
  @DisplayName("execute() lanza UnsupportedExportFormatException si el formato no existe")
  void shouldRejectUnknownFormat() {
    when(jsonExporter.format()).thenReturn(ExportFormat.JSON);
    final ExportReportService service = serviceWith(jsonExporter);
    final ExportReportCommand command = new ExportReportCommand(RESULT, "csv");

    assertThrows(UnsupportedExportFormatException.class, () -> service.execute(command));
  }

  @Test
  @DisplayName("execute() lanza UnsupportedExportFormatException si no hay estrategia para el formato")
  void shouldRejectFormatWithoutStrategy() {
    when(jsonExporter.format()).thenReturn(ExportFormat.JSON);
    final ExportReportService service = serviceWith(jsonExporter);
    final ExportReportCommand command = new ExportReportCommand(RESULT, "excel");

    assertThrows(UnsupportedExportFormatException.class, () -> service.execute(command));
    verify(jsonExporter, never()).export(any(), any());
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException si el formato está en blanco")
  void shouldRejectBlankFormat() {
    when(jsonExporter.format()).thenReturn(ExportFormat.JSON);
    final ExportReportService service = serviceWith(jsonExporter);
    final ExportReportCommand command = new ExportReportCommand(RESULT, " ");

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
  }

  @Test
  @DisplayName("El constructor rechaza dos estrategias para el mismo formato")
  void shouldRejectDuplicatedStrategies() {
    when(jsonExporter.format()).thenReturn(ExportFormat.JSON);
    when(pdfExporter.format()).thenReturn(ExportFormat.JSON);

    assertThrows(IllegalArgumentException.class, () -> serviceWith(jsonExporter, pdfExporter));
  }
}
