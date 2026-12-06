package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.RunCensusQueryPort;
import com.jcaa.usersmanagement.application.service.dto.command.RunCensusQueryCommand;
import com.jcaa.usersmanagement.domain.exception.CensusQueryNotFoundException;
import com.jcaa.usersmanagement.domain.exception.InvalidQueryFilterException;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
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

@DisplayName("RunCensusQueryService")
@ExtendWith(MockitoExtension.class)
class RunCensusQueryServiceTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-11-15T10:00:00Z"), ZoneOffset.UTC);

  @Mock private RunCensusQueryPort runCensusQueryPort;

  private RunCensusQueryService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service = new RunCensusQueryService(runCensusQueryPort, validatorFactory.getValidator(), CLOCK);
    }
  }

  @Test
  @DisplayName("execute() envía al puerto la consulta identificada y los filtros normalizados")
  void shouldRunQueryWithNormalizedFilters() {
    final QueryResultModel expected =
        new QueryResultModel(
            CensusQuery.PEOPLE_OF_MUNICIPALITY,
            Map.of("codigo_municipio", "13034"),
            List.of("id_persona"),
            List.of(List.of("P001")),
            LocalDateTime.of(2026, 11, 15, 10, 0));
    when(runCensusQueryPort.run(any(), any())).thenReturn(expected);

    final QueryResultModel result =
        service.execute(new RunCensusQueryCommand(13, Map.of("codigo_municipio", " 13034 ")));

    assertSame(expected, result);
    verify(runCensusQueryPort)
        .run(eq(CensusQuery.PEOPLE_OF_MUNICIPALITY), eq(Map.of("codigo_municipio", "13034")));
  }

  @Test
  @DisplayName("execute() usa la fecha del reloj cuando la fecha de referencia es opcional y vacía")
  void shouldUseClockDateForOptionalReferenceDate() {
    final QueryResultModel expected =
        new QueryResultModel(
            CensusQuery.AVERAGE_AGE,
            Map.of("fecha_referencia", "2026-11-15"),
            List.of("edad_promedio"),
            List.of(List.of("37.9")),
            LocalDateTime.of(2026, 11, 15, 10, 0));
    when(runCensusQueryPort.run(any(), any())).thenReturn(expected);

    service.execute(new RunCensusQueryCommand(4, Map.of()));

    verify(runCensusQueryPort)
        .run(eq(CensusQuery.AVERAGE_AGE), eq(Map.of("fecha_referencia", "2026-11-15")));
  }

  @Test
  @DisplayName("execute() lanza CensusQueryNotFoundException si la consulta no está implementada")
  void shouldThrowWhenQueryDoesNotExist() {
    final RunCensusQueryCommand command = new RunCensusQueryCommand(99, Map.of());

    assertThrows(CensusQueryNotFoundException.class, () -> service.execute(command));
    verifyNoInteractions(runCensusQueryPort);
  }

  @Test
  @DisplayName("execute() lanza InvalidQueryFilterException y no consulta la base si el filtro es inválido")
  void shouldThrowWhenFilterIsInvalid() {
    final RunCensusQueryCommand command =
        new RunCensusQueryCommand(14, Map.of("codigo_municipio", "ABC"));

    assertThrows(InvalidQueryFilterException.class, () -> service.execute(command));
    verifyNoInteractions(runCensusQueryPort);
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException cuando falta el número de consulta")
  void shouldThrowWhenQueryNumberIsNull() {
    final RunCensusQueryCommand command = new RunCensusQueryCommand(null, Map.of());

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
    verifyNoInteractions(runCensusQueryPort);
  }
}
