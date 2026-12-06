package com.jcaa.usersmanagement.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("QueryResultModel")
class QueryResultModelTest {

  private static final LocalDateTime EXECUTED_AT = LocalDateTime.of(2026, 11, 15, 10, 30);

  @Test
  @DisplayName("recordCount() devuelve la cantidad de filas")
  void shouldCountRows() {
    final QueryResultModel result =
        new QueryResultModel(
            CensusQuery.PEOPLE_OF_MUNICIPALITY,
            Map.of("codigo_municipio", "13034"),
            List.of("id_persona", "nombres"),
            List.of(List.of("P001", "Ana"), List.of("P003", "Lucía")),
            EXECUTED_AT);

    assertEquals(2, result.recordCount());
  }

  @Test
  @DisplayName("Copia defensiva: cambiar la lista original no altera el resultado")
  void shouldCopyRowsDefensively() {
    final List<List<String>> rows = new ArrayList<>();
    rows.add(List.of("P001", "Ana"));
    final QueryResultModel result =
        new QueryResultModel(
            CensusQuery.PEOPLE_OF_MUNICIPALITY, Map.of(), List.of("id", "nombre"), rows, EXECUTED_AT);

    rows.add(List.of("P002", "Carlos"));

    assertAll(
        () -> assertEquals(1, result.recordCount()),
        () ->
            assertThrows(
                UnsupportedOperationException.class, () -> result.getRows().add(List.of("x", "y"))));
  }

  @Test
  @DisplayName("Rechaza una fila con una cantidad de valores distinta a las columnas")
  void shouldRejectRowWithWrongSize() {
    final List<String> columns = List.of("id", "nombre");
    final List<List<String>> rows = List.of(List.of("P001"));

    assertThrows(
        IllegalArgumentException.class,
        () ->
            new QueryResultModel(
                CensusQuery.PEOPLE_OF_MUNICIPALITY, Map.of(), columns, rows, EXECUTED_AT));
  }
}
