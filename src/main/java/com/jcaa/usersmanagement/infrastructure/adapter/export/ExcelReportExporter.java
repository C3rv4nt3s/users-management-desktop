package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Estrategia de exportación a Excel (.xlsx). */
public final class ExcelReportExporter implements ReportExporterPort {

  @Override
  public ExportFormat format() {
    return ExportFormat.EXCEL;
  }

  @Override
  public Path export(final QueryResultModel result, final Path targetFile) {
    try {
      ExportFiles.prepareTarget(targetFile);
      XlsxWorkbookWriter.write(
          targetFile,
          "Consulta " + result.getQuery().number(),
          result.getQuery().title(),
          List.of(
              "Filtros: " + ExportFiles.describeFilters(result),
              "Ejecutada: " + ExportFiles.DATE_TIME.format(result.getExecutedAt())
                  + "   |   Registros: " + result.recordCount()),
          result.getColumns(),
          result.getRows());
      return targetFile;
    } catch (final IOException exception) {
      throw ReportExportException.becauseFileCouldNotBeWritten(
          targetFile.toString(), exception.getMessage());
    }
  }
}
