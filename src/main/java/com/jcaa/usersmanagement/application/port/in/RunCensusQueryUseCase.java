package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.RunCensusQueryCommand;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface RunCensusQueryUseCase {
  QueryResultModel execute(@NotNull @Valid RunCensusQueryCommand command);
}
