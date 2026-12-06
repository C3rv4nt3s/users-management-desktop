package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.RunCensusQueryUseCase;
import com.jcaa.usersmanagement.application.port.out.RunCensusQueryPort;
import com.jcaa.usersmanagement.application.service.dto.command.RunCensusQueryCommand;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

/**
 * Caso de uso: ejecutar una consulta del CEA. Identifica la consulta, valida y normaliza sus
 * filtros en el dominio y delega la ejecución al puerto de salida (adaptador JDBC).
 */
@RequiredArgsConstructor
public final class RunCensusQueryService implements RunCensusQueryUseCase {

  private final RunCensusQueryPort runCensusQueryPort;
  private final Validator validator;
  private final Clock clock;

  @Override
  public QueryResultModel execute(final RunCensusQueryCommand command) {
    validateCommand(command);

    final CensusQuery query = CensusQuery.fromNumber(command.queryNumber());
    final Map<String, String> filters =
        query.normalizeFilters(command.filters(), LocalDate.now(clock));
    return runCensusQueryPort.run(query, filters);
  }

  private void validateCommand(final RunCensusQueryCommand command) {
    final Set<ConstraintViolation<RunCensusQueryCommand>> violations = validator.validate(command);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
