package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.CensusQueryNotFoundException;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.exception.InvalidQueryFilterException;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.exception.UnsupportedExportFormatException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CensusQueryResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ExportedReportResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryFilterResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryResultResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Submenú de consultas del CEA: elige una consulta, pide sus filtros, muestra el resultado y
 * permite exportarlo (JSON, Excel o PDF) y notificarlo por correo. Si la base de datos no responde
 * o el correo falla, informa el problema y vuelve al menú sin cerrar la aplicación.
 */
@RequiredArgsConstructor
public final class CensusReportsHandler implements OperationHandler {

  private static final Set<String> YES = Set.of("y", "yes", "s", "si", "sí");

  private final ReportController reportController;
  private final ConsoleIO console;
  private final QueryResultPrinter printer;

  @Override
  public void handle() {
    final List<CensusQueryResponse> queries = reportController.listQueries();
    printQueries(queries);
    final int number = console.readInt("  Query number (0 = back to the main menu): ");
    if (number == 0) {
      return;
    }
    final CensusQueryResponse selected =
        queries.stream().filter(query -> query.number() == number).findFirst().orElse(null);
    if (selected == null) {
      console.println("  [ERROR] Query #" + number + " is not implemented. Choose one from the list.");
      return;
    }

    final QueryResultResponse result;
    try {
      result = reportController.runQuery(number, readFilters(selected));
    } catch (final PersistenceException exception) {
      console.println("  [ERROR] The database did not respond: " + exception.getMessage());
      console.println("          Check your connection and try again. Back to the main menu.");
      return;
    } catch (final InvalidQueryFilterException | CensusQueryNotFoundException exception) {
      console.println("  [ERROR] " + exception.getMessage());
      return;
    }
    printer.print(result);
    offerExports(result);
  }

  private void printQueries(final List<CensusQueryResponse> queries) {
    console.println();
    console.println("  CENSUS QUERIES (number from the CEA list)");
    queries.forEach(query -> console.printf("  [%2d] %s%n", query.number(), query.statement()));
  }

  private Map<String, String> readFilters(final CensusQueryResponse query) {
    final Map<String, String> filters = new LinkedHashMap<>();
    for (final QueryFilterResponse filter : query.filters()) {
      final String prompt = "  " + filter.label() + ": ";
      filters.put(
          filter.name(), filter.required() ? console.readRequired(prompt) : console.readOptional(prompt));
    }
    return filters;
  }

  private void offerExports(final QueryResultResponse result) {
    while (true) {
      final String format =
          console.readOptional("  Export this result? [json/excel/pdf] (Enter = finish): ");
      if (format.isBlank()) {
        return;
      }
      final ExportedReportResponse report;
      try {
        report = reportController.exportReport(result, format);
      } catch (final UnsupportedExportFormatException | ReportExportException exception) {
        console.println("  [ERROR] Export: " + exception.getMessage());
        continue;
      }
      console.println(
          "  [OK] Export: " + report.format() + " file created -> " + report.filePath()
              + " (" + report.recordCount() + " record(s))");
      final String notification = offerNotification(report);
      console.println(
          "  Summary -> Export: OK (" + report.filePath() + ") | Notification: " + notification);
    }
  }

  private String offerNotification(final ExportedReportResponse report) {
    final String answer =
        console.readOptional("  Send an email notification about this report? [y/N]: ");
    if (!YES.contains(answer.toLowerCase())) {
      return "NOT SENT (skipped by the user)";
    }
    final String defaultRecipient = reportController.defaultRecipient();
    String recipient =
        console.readOptional(
            defaultRecipient.isBlank()
                ? "  Recipient email: "
                : "  Recipient email [" + defaultRecipient + "]: ");
    if (recipient.isBlank()) {
      recipient = defaultRecipient.isBlank() ? console.readRequired("  Recipient email: ") : defaultRecipient;
    }
    try {
      reportController.notifyReport(recipient, report);
      console.println("  [OK] Notification: email sent to " + recipient);
      return "SENT to " + recipient;
    } catch (final EmailSenderException
        | ConstraintViolationException
        | IllegalArgumentException exception) {
      console.println("  [ERROR] Notification: the email could not be sent -> " + exception.getMessage());
      console.println("          The exported file was kept: " + report.filePath());
      return "FAILED (the file was kept)";
    }
  }
}
