package com.jcaa.usersmanagement.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.exception.CensusQueryNotFoundException;
import com.jcaa.usersmanagement.domain.exception.InvalidQueryFilterException;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("CensusQuery")
class CensusQueryTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 11, 15);

  @ParameterizedTest
  @ValueSource(ints = {4, 13, 14, 15, 18, 26})
  @DisplayName("fromNumber() encuentra cada consulta implementada por su número del CEA")
  void shouldFindEveryImplementedQuery(final int number) {
    assertEquals(number, CensusQuery.fromNumber(number).number());
  }

  @Test
  @DisplayName("fromNumber() lanza CensusQueryNotFoundException para un número no implementado")
  void shouldThrowForUnknownNumber() {
    assertThrows(CensusQueryNotFoundException.class, () -> CensusQuery.fromNumber(99));
  }

  @Test
  @DisplayName("title() incluye el número y el enunciado original")
  void shouldBuildTitleWithNumberAndStatement() {
    assertEquals(
        "Consulta #13: Seleccionar todas las personas de un municipio específico.",
        CensusQuery.PEOPLE_OF_MUNICIPALITY.title());
  }

  @Test
  @DisplayName("normalizeFilters() limpia y valida el código de municipio")
  void shouldNormalizeMunicipalityCode() {
    final Map<String, String> result =
        CensusQuery.PEOPLE_OF_MUNICIPALITY.normalizeFilters(
            Map.of("codigo_municipio", " 13034 "), TODAY);

    assertEquals(Map.of("codigo_municipio", "13034"), result);
  }

  @Test
  @DisplayName("normalizeFilters() rechaza un código de municipio inválido")
  void shouldRejectInvalidMunicipalityCode() {
    final Map<String, String> raw = Map.of("codigo_municipio", "13-34");

    assertThrows(
        InvalidQueryFilterException.class,
        () -> CensusQuery.COUNT_PEOPLE_IN_MUNICIPALITY.normalizeFilters(raw, TODAY));
  }

  @Test
  @DisplayName("normalizeFilters() exige los filtros obligatorios")
  void shouldRequireMandatoryFilters() {
    final Map<String, String> raw = Map.of();

    assertThrows(
        InvalidQueryFilterException.class,
        () -> CensusQuery.PEOPLE_IN_FOREIGN_COUNTRY.normalizeFilters(raw, TODAY));
  }

  @Test
  @DisplayName("normalizeFilters() usa la fecha de hoy cuando la fecha de referencia viene vacía")
  void shouldUseTodayWhenOptionalDateIsBlank() {
    final Map<String, String> result =
        CensusQuery.AVERAGE_AGE.normalizeFilters(Map.of("fecha_referencia", "  "), TODAY);

    assertEquals("2026-11-15", result.get("fecha_referencia"));
  }

  @Test
  @DisplayName("normalizeFilters() rechaza una fecha con formato inválido")
  void shouldRejectInvalidDate() {
    final Map<String, String> raw = Map.of("fecha_referencia", "15/11/2026");

    assertThrows(
        InvalidQueryFilterException.class, () -> CensusQuery.AVERAGE_AGE.normalizeFilters(raw, TODAY));
  }

  @Test
  @DisplayName("normalizeFilters() rechaza un texto demasiado largo")
  void shouldRejectTooLongText() {
    final Map<String, String> raw = Map.of("pais", "x".repeat(81));

    assertThrows(
        InvalidQueryFilterException.class,
        () -> CensusQuery.PEOPLE_IN_FOREIGN_COUNTRY.normalizeFilters(raw, TODAY));
  }

  @Test
  @DisplayName("Una consulta sin filtros devuelve un mapa vacío")
  void shouldReturnEmptyFiltersForQueryWithoutFilters() {
    assertTrue(CensusQuery.PEOPLE_LIVING_WHERE_REGISTERED.normalizeFilters(null, TODAY).isEmpty());
  }
}
