package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface ExportReportUseCase {
  ExportedReportModel execute(@NotNull @Valid ExportReportCommand command);
}
