package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportGeneratedCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface NotifyReportGeneratedUseCase {
  void execute(@NotNull @Valid NotifyReportGeneratedCommand command);
}
