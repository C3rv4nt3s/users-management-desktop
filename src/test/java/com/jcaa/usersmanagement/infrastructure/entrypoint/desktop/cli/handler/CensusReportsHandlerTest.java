package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CensusQueryResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ExportedReportResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryFilterResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryResultResponse;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests del submenú de consultas: el controlador es simulado y la consola trabaja en memoria. */
@DisplayName("CensusReportsHandler")
@ExtendWith(MockitoExtension.class)
class CensusReportsHandlerTest {

  private static final List<CensusQueryResponse> QUERIES =
      List.of(new CensusQueryResponse(13, "Seleccionar todas las personas de un municipio específico.",
          List.of(new QueryFilterResponse("codigo_municipio", "Municipality code", true))));
  private static final QueryResultResponse RESULT =
      new QueryResultResponse(13, "Consulta #13: personas de un municipio", Map.of("codigo_municipio", "13034"),
          List.of("id_persona", "nombres"), List.of(List.of("P001", "Ana"), List.of("P003", "Lucía")),
          "2026-11-15T10:30");
  private static final ExportedReportResponse REPORT =
      new ExportedReportResponse(13, "Consulta #13", "JSON", 2, "/tmp/reports/consulta-13.json",
          "2026-11-15T10:31");

  @Mock private ReportController reportController;

  private ByteArrayOutputStream output;

  @BeforeEach
  void setUp() {
    output = new ByteArrayOutputStream();
  }

  private CensusReportsHandler handlerWithInput(final String input) {
    final ConsoleIO console =
        new ConsoleIO(new Scanner(input), new PrintStream(output, true, StandardCharsets.UTF_8));
    return new CensusReportsHandler(reportController, console, new QueryResultPrinter(console));
  }

  private String screen() {
    return output.toString(StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("Ejecuta la consulta, exporta a JSON y notifica al destinatario por defecto")
  void shouldRunExportAndNotify() {
    when(reportController.listQueries()).thenReturn(QUERIES);
    when(reportController.runQuery(13, Map.of("codigo_municipio", "13034"))).thenReturn(RESULT);
    when(reportController.exportReport(RESULT, "json")).thenReturn(REPORT);
    when(reportController.defaultRecipient()).thenReturn("prueba@example.com");

    handlerWithInput("13\n13034\njson\ny\n\n\n").handle();

    verify(reportController).notifyReport("prueba@example.com", REPORT);
    assertAll(
        () -> assertTrue(screen().contains("| P003       | Lucía   |")),
        () -> assertTrue(screen().contains("[OK] Export: JSON file created")),
        () -> assertTrue(screen().contains("[OK] Notification: email sent to prueba@example.com")),
        () -> assertTrue(screen().contains("Summary -> Export: OK")));
  }

  @Test
  @DisplayName("Si la base de datos no responde, informa el fallo y vuelve al menú sin exportar")
  void shouldReportDatabaseFailureAndReturn() {
    when(reportController.listQueries()).thenReturn(QUERIES);
    when(reportController.runQuery(eq(13), anyMap()))
        .thenThrow(PersistenceException.becauseCensusQueryFailed(13, new SQLException("timeout")));

    handlerWithInput("13\n13034\n").handle();

    assertTrue(screen().contains("[ERROR] The database did not respond"));
    verify(reportController, never()).exportReport(any(), any());
  }

  @Test
  @DisplayName("Si falla el correo, conserva el archivo y muestra por separado exportación y notificación")
  void shouldKeepFileWhenEmailFails() {
    when(reportController.listQueries()).thenReturn(QUERIES);
    when(reportController.runQuery(eq(13), anyMap())).thenReturn(RESULT);
    when(reportController.exportReport(RESULT, "json")).thenReturn(REPORT);
    when(reportController.defaultRecipient()).thenReturn("");
    doThrow(EmailSenderException.becauseSmtpFailed("prueba@example.com", "Authentication failed"))
        .when(reportController)
        .notifyReport("prueba@example.com", REPORT);

    handlerWithInput("13\n13034\njson\ns\nprueba@example.com\n\n").handle();

    assertAll(
        () -> assertTrue(screen().contains("[OK] Export: JSON file created")),
        () -> assertTrue(screen().contains("[ERROR] Notification: the email could not be sent")),
        () -> assertTrue(screen().contains("The exported file was kept: /tmp/reports/consulta-13.json")),
        () -> assertTrue(screen().contains("Notification: FAILED (the file was kept)")));
  }

  @Test
  @DisplayName("Con 0 vuelve al menú principal sin ejecutar nada")
  void shouldGoBackWithZero() {
    when(reportController.listQueries()).thenReturn(QUERIES);

    handlerWithInput("0\n").handle();

    verify(reportController, never()).runQuery(anyInt(), anyMap());
  }

  @Test
  @DisplayName("Avisa cuando el número de consulta no está implementado")
  void shouldRejectUnknownQueryNumber() {
    when(reportController.listQueries()).thenReturn(QUERIES);

    handlerWithInput("99\n").handle();

    assertTrue(screen().contains("Query #99 is not implemented"));
  }
}
