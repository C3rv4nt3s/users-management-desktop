package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.NotifyReportGeneratedUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportGeneratedCommand;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Set;

/**
 * Caso de uso: notificar por correo que se generó un reporte. Reutiliza el puerto de salida
 * EmailSenderPort (adaptador SMTP). El correo solo lleva el nombre de la consulta, la fecha, el
 * formato, la cantidad de registros y el nombre del archivo: nunca datos personales ni contraseñas.
 */
@RequiredArgsConstructor
public final class NotifyReportGeneratedService implements NotifyReportGeneratedUseCase {

  private static final String TEMPLATE_PATH = "/templates/report-generated.html";
  private static final String SUBJECT = "Reporte generado: Consulta #%d (%s)";
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final EmailSenderPort emailSenderPort;
  private final Validator validator;

  @Override
  public void execute(final NotifyReportGeneratedCommand command) {
    validateCommand(command);

    final ExportedReportModel report = command.report();
    final String subject =
        String.format(SUBJECT, report.getQuery().number(), report.getFormat().displayName());
    final String body =
        render(
            Map.of(
                "recipientName", command.recipientName(),
                "queryTitle", report.getQuery().title(),
                "generatedAt", DATE_FORMAT.format(report.getGeneratedAt()),
                "format", report.getFormat().displayName(),
                "recordCount", String.valueOf(report.getRecordCount()),
                "fileName", report.fileName()));

    emailSenderPort.send(
        new EmailDestinationModel(command.recipientEmail(), command.recipientName(), subject, body));
  }

  private static String render(final Map<String, String> values) {
    String html = loadTemplate();
    for (final Map.Entry<String, String> entry : values.entrySet()) {
      html = html.replace("{{" + entry.getKey() + "}}", escapeHtml(entry.getValue()));
    }
    return html;
  }

  private static String loadTemplate() {
    try (final InputStream input =
        NotifyReportGeneratedService.class.getResourceAsStream(TEMPLATE_PATH)) {
      if (input == null) {
        throw new IllegalStateException("Email template not found: " + TEMPLATE_PATH);
      }
      return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    } catch (final IOException exception) {
      throw new UncheckedIOException("Email template could not be read: " + TEMPLATE_PATH, exception);
    }
  }

  private static String escapeHtml(final String value) {
    return value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }

  private void validateCommand(final NotifyReportGeneratedCommand command) {
    final Set<ConstraintViolation<NotifyReportGeneratedCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
