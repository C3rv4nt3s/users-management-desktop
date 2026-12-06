package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Estrategia de exportación a JSON (Jackson), con los registros como objetos columna → valor. */
public final class JsonReportExporter implements ReportExporterPort {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public ExportFormat format() {
    return ExportFormat.JSON;
  }

  @Override
  public Path export(final QueryResultModel result, final Path targetFile) {
    try {
      ExportFiles.prepareTarget(targetFile);
      objectMapper.writerWithDefaultPrettyPrinter().writeValue(targetFile.toFile(), toDocument(result));
      return targetFile;
    } catch (final IOException exception) {
      throw ReportExportException.becauseFileCouldNotBeWritten(
          targetFile.toString(), exception.getMessage());
    }
  }

  private static Map<String, Object> toDocument(final QueryResultModel result) {
    final Map<String, Object> query = new LinkedHashMap<>();
    query.put("numero", result.getQuery().number());
    query.put("enunciado", result.getQuery().statement());
    query.put("filtros", result.getFilters());

    final List<Map<String, String>> records = new ArrayList<>();
    for (final List<String> row : result.getRows()) {
      final Map<String, String> record = new LinkedHashMap<>();
      for (int index = 0; index < result.getColumns().size(); index++) {
        record.put(result.getColumns().get(index), row.get(index));
      }
      records.add(record);
    }

    final Map<String, Object> document = new LinkedHashMap<>();
    document.put("consulta", query);
    document.put("ejecutadaEn", ExportFiles.DATE_TIME.format(result.getExecutedAt()));
    document.put("totalRegistros", result.recordCount());
    document.put("columnas", result.getColumns());
    document.put("registros", records);
    return document;
  }
}
