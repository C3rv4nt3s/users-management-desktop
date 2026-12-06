package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.mapper;

import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.ExportedReportModel;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CensusQueryResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ExportedReportResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryFilterResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryResultResponse;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public final class ReportDesktopMapper {

  private ReportDesktopMapper() {}

  public static CensusQueryResponse toResponse(final CensusQuery query) {
    return new CensusQueryResponse(
        query.number(),
        query.statement(),
        query.filters().stream()
            .map(filter -> new QueryFilterResponse(filter.name(), filter.label(), filter.required()))
            .toList());
  }

  public static QueryResultResponse toResponse(final QueryResultModel result) {
    return new QueryResultResponse(
        result.getQuery().number(),
        result.getQuery().title(),
        result.getFilters(),
        result.getColumns(),
        result.getRows(),
        result.getExecutedAt().truncatedTo(ChronoUnit.SECONDS).toString());
  }

  public static QueryResultModel toModel(final QueryResultResponse response) {
    return new QueryResultModel(
        CensusQuery.fromNumber(response.queryNumber()),
        response.filters(),
        response.columns(),
        response.rows(),
        LocalDateTime.parse(response.executedAt()));
  }

  public static ExportedReportResponse toResponse(final ExportedReportModel report) {
    return new ExportedReportResponse(
        report.getQuery().number(),
        report.getQuery().title(),
        report.getFormat().displayName(),
        report.getRecordCount(),
        report.getFile().toAbsolutePath().toString(),
        report.getGeneratedAt().truncatedTo(ChronoUnit.SECONDS).toString());
  }

  public static ExportedReportModel toModel(final ExportedReportResponse response) {
    return new ExportedReportModel(
        CensusQuery.fromNumber(response.queryNumber()),
        ExportFormat.from(response.format()),
        response.recordCount(),
        Path.of(response.filePath()),
        LocalDateTime.parse(response.generatedAt()));
  }
}
