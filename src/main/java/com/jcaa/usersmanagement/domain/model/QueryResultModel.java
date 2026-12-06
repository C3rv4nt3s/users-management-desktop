package com.jcaa.usersmanagement.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.Value;

/**
 * Resultado de ejecutar una consulta del Censo: columnas y filas (como texto) más los datos que
 * necesitan los exportadores y la notificación (consulta, filtros aplicados y fecha).
 */
@Value
public class QueryResultModel {

  CensusQuery query;
  Map<String, String> filters;
  List<String> columns;
  List<List<String>> rows;
  LocalDateTime executedAt;

  public QueryResultModel(
      final CensusQuery query,
      final Map<String, String> filters,
      final List<String> columns,
      final List<List<String>> rows,
      final LocalDateTime executedAt) {
    this.query = Objects.requireNonNull(query, "query is required");
    this.filters =
        Collections.unmodifiableMap(
            new LinkedHashMap<>(Objects.requireNonNull(filters, "filters are required")));
    this.columns = List.copyOf(Objects.requireNonNull(columns, "columns are required"));
    this.rows = copyRows(Objects.requireNonNull(rows, "rows are required"), this.columns.size());
    this.executedAt = Objects.requireNonNull(executedAt, "executedAt is required");
  }

  private static List<List<String>> copyRows(
      final List<List<String>> rows, final int columnCount) {
    final List<List<String>> copy = new ArrayList<>(rows.size());
    for (final List<String> row : rows) {
      if (row.size() != columnCount) {
        throw new IllegalArgumentException(
            "Every row must have " + columnCount + " values, but one has " + row.size() + ".");
      }
      copy.add(List.copyOf(row));
    }
    return Collections.unmodifiableList(copy);
  }

  public int recordCount() {
    return rows.size();
  }
}
