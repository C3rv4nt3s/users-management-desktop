package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportGeneratedUseCase;
import com.jcaa.usersmanagement.application.port.in.RunCensusQueryUseCase;
import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportGeneratedCommand;
import com.jcaa.usersmanagement.application.service.dto.command.RunCensusQueryCommand;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CensusQueryResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ExportedReportResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryResultResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper.ReportDesktopMapper;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Adaptador de entrada (consola) para las consultas, exportaciones y notificaciones del CEA. */
@RequiredArgsConstructor
public final class ReportController {

  private final RunCensusQueryUseCase runCensusQueryUseCase;
  private final ExportReportUseCase exportReportUseCase;
  private final NotifyReportGeneratedUseCase notifyReportGeneratedUseCase;
  private final String defaultRecipient;

  public List<CensusQueryResponse> listQueries() {
    return Arrays.stream(CensusQuery.values()).map(ReportDesktopMapper::toResponse).toList();
  }

  public QueryResultResponse runQuery(final int queryNumber, final Map<String, String> filters) {
    final var result = runCensusQueryUseCase.execute(new RunCensusQueryCommand(queryNumber, filters));
    return ReportDesktopMapper.toResponse(result);
  }

  public ExportedReportResponse exportReport(final QueryResultResponse result, final String format) {
    final var command = new ExportReportCommand(ReportDesktopMapper.toModel(result), format);
    return ReportDesktopMapper.toResponse(exportReportUseCase.execute(command));
  }

  public void notifyReport(final String recipientEmail, final ExportedReportResponse report) {
    notifyReportGeneratedUseCase.execute(
        new NotifyReportGeneratedCommand(
            recipientEmail, recipientName(recipientEmail), ReportDesktopMapper.toModel(report)));
  }

  public String defaultRecipient() {
    return defaultRecipient == null ? "" : defaultRecipient.trim();
  }

  private static String recipientName(final String recipientEmail) {
    final int at = recipientEmail == null ? -1 : recipientEmail.indexOf('@');
    return at > 0 ? recipientEmail.substring(0, at) : "usuario";
  }
}
