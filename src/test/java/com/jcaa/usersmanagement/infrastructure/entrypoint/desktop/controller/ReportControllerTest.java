package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportGeneratedUseCase;
import com.jcaa.usersmanagement.application.port.in.RunCensusQueryUseCase;
import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportGeneratedCommand;
import com.jcaa.usersmanagement.application.service.dto.command.RunCensusQueryCommand;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CensusQueryResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ExportedReportResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryResultResponse;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ReportController")
@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

  private static final LocalDateTime AT = LocalDateTime.of(2026, 11, 15, 10, 30);
  private static final QueryResultModel RESULT =
      new QueryResultModel(
          CensusQuery.COUNT_PEOPLE_IN_MUNICIPALITY,
          Map.of("codigo_municipio", "13034"),
          List.of("codigo_municipio", "total_personas"),
          List.of(List.of("13034", "7")),
          AT);

  @Mock private RunCensusQueryUseCase runCensusQueryUseCase;
  @Mock private ExportReportUseCase exportReportUseCase;
  @Mock private NotifyReportGeneratedUseCase notifyReportGeneratedUseCase;

  private ReportController controller;

  @BeforeEach
  void setUp() {
    controller =
        new ReportController(
            runCensusQueryUseCase, exportReportUseCase, notifyReportGeneratedUseCase, " prueba@example.com ");
  }

  @Test
  @DisplayName("listQueries() expone las 6 consultas con sus filtros")
  void shouldListImplementedQueries() {
    final List<CensusQueryResponse> queries = controller.listQueries();

    assertAll(
        () -> assertEquals(List.of(4, 13, 14, 15, 18, 26), queries.stream().map(CensusQueryResponse::number).toList()),
        () -> assertEquals("codigo_municipio", queries.get(1).filters().get(0).name()),
        () -> assertTrue(queries.get(5).filters().isEmpty()));
  }

  @Test
  @DisplayName("runQuery() arma el command y mapea el resultado a la respuesta")
  void shouldRunQueryAndMapResult() {
    when(runCensusQueryUseCase.execute(any())).thenReturn(RESULT);

    final QueryResultResponse response = controller.runQuery(14, Map.of("codigo_municipio", "13034"));

    final ArgumentCaptor<RunCensusQueryCommand> captor = ArgumentCaptor.forClass(RunCensusQueryCommand.class);
    verify(runCensusQueryUseCase).execute(captor.capture());
    assertAll(
        () -> assertEquals(14, captor.getValue().queryNumber()),
        () -> assertEquals(14, response.queryNumber()),
        () -> assertEquals(1, response.recordCount()),
        () -> assertEquals("2026-11-15T10:30", response.executedAt()));
  }

  @Test
  @DisplayName("exportReport() reconstruye el resultado y devuelve los datos del archivo")
  void shouldExportReport() {
    when(exportReportUseCase.execute(any()))
        .thenReturn(new ExportedReportModel(
            CensusQuery.COUNT_PEOPLE_IN_MUNICIPALITY, ExportFormat.EXCEL, 1, Path.of("reports/r.xlsx"), AT));
    final QueryResultResponse response =
        new QueryResultResponse(14, "t", Map.of("codigo_municipio", "13034"),
            List.of("codigo_municipio", "total_personas"), List.of(List.of("13034", "7")), "2026-11-15T10:30");

    final ExportedReportResponse report = controller.exportReport(response, "excel");

    final ArgumentCaptor<ExportReportCommand> captor = ArgumentCaptor.forClass(ExportReportCommand.class);
    verify(exportReportUseCase).execute(captor.capture());
    assertAll(
        () -> assertEquals(RESULT, captor.getValue().result()),
        () -> assertEquals("excel", captor.getValue().format()),
        () -> assertEquals("Excel", report.format()),
        () -> assertTrue(report.filePath().endsWith("r.xlsx")));
  }

  @Test
  @DisplayName("notifyReport() envía el command con el destinatario y el reporte")
  void shouldNotifyReport() {
    final ExportedReportResponse report =
        new ExportedReportResponse(14, "t", "PDF", 1, Path.of("reports/r.pdf").toAbsolutePath().toString(),
            "2026-11-15T10:30");

    controller.notifyReport("docente@example.com", report);

    final ArgumentCaptor<NotifyReportGeneratedCommand> captor =
        ArgumentCaptor.forClass(NotifyReportGeneratedCommand.class);
    verify(notifyReportGeneratedUseCase).execute(captor.capture());
    assertAll(
        () -> assertEquals("docente@example.com", captor.getValue().recipientEmail()),
        () -> assertEquals("docente", captor.getValue().recipientName()),
        () -> assertEquals(ExportFormat.PDF, captor.getValue().report().getFormat()),
        () -> assertEquals("r.pdf", captor.getValue().report().fileName()));
  }

  @Test
  @DisplayName("defaultRecipient() devuelve el correo configurado sin espacios")
  void shouldTrimDefaultRecipient() {
    assertEquals("prueba@example.com", controller.defaultRecipient());
  }
}
