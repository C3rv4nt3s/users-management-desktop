package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportGeneratedCommand;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("NotifyReportGeneratedService")
@ExtendWith(MockitoExtension.class)
class NotifyReportGeneratedServiceTest {

  private static final ExportedReportModel REPORT =
      new ExportedReportModel(
          CensusQuery.PEOPLE_OF_MUNICIPALITY,
          ExportFormat.PDF,
          7,
          Path.of("reports", "consulta-13-20261115-103000.pdf"),
          LocalDateTime.of(2026, 11, 15, 10, 30, 0));

  @Mock private EmailSenderPort emailSenderPort;

  private NotifyReportGeneratedService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service = new NotifyReportGeneratedService(emailSenderPort, validatorFactory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() envía un correo con consulta, fecha, formato, registros y archivo")
  void shouldSendEmailWithReportSummary() {
    service.execute(new NotifyReportGeneratedCommand("prueba@example.com", "Docente", REPORT));

    final ArgumentCaptor<EmailDestinationModel> captor =
        ArgumentCaptor.forClass(EmailDestinationModel.class);
    verify(emailSenderPort).send(captor.capture());
    final EmailDestinationModel email = captor.getValue();
    assertAll(
        () -> assertEquals("prueba@example.com", email.getDestinationEmail()),
        () -> assertEquals("Reporte generado: Consulta #13 (PDF)", email.getSubject()),
        () -> assertTrue(email.getBody().contains("Consulta #13")),
        () -> assertTrue(email.getBody().contains("2026-11-15 10:30:00")),
        () -> assertTrue(email.getBody().contains(">PDF<")),
        () -> assertTrue(email.getBody().contains(">7<")),
        () -> assertTrue(email.getBody().contains("consulta-13-20261115-103000.pdf")),
        () -> assertFalse(email.getBody().contains("{{"), "no deben quedar marcadores sin reemplazar"));
  }

  @Test
  @DisplayName("execute() rechaza un correo de destino inválido sin intentar enviar")
  void shouldRejectInvalidRecipient() {
    final NotifyReportGeneratedCommand command =
        new NotifyReportGeneratedCommand("no-es-un-correo", "Docente", REPORT);

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
    verifyNoInteractions(emailSenderPort);
  }

  @Test
  @DisplayName("execute() propaga EmailSenderException cuando el servidor SMTP falla")
  void shouldPropagateSmtpFailure() {
    doThrow(EmailSenderException.becauseSmtpFailed("prueba@example.com", "timeout"))
        .when(emailSenderPort)
        .send(any());
    final NotifyReportGeneratedCommand command =
        new NotifyReportGeneratedCommand("prueba@example.com", "Docente", REPORT);

    assertThrows(EmailSenderException.class, () -> service.execute(command));
  }
}
