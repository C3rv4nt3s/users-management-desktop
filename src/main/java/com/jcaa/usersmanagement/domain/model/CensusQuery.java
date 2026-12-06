package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.exception.CensusQueryNotFoundException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de consultas implementadas del listado del Caso de Estudio Asignado (Censo de
 * población). El número y el enunciado son los originales del listado del CEA.
 */
public enum CensusQuery {
  AVERAGE_AGE(
      4,
      "Seleccionar la edad promedio de todas las personas.",
      List.of(
          QueryFilter.optionalDate(
              "fecha_referencia", "Reference date YYYY-MM-DD (press Enter for today)"))),
  PEOPLE_OF_MUNICIPALITY(
      13,
      "Seleccionar todas las personas de un municipio específico.",
      List.of(QueryFilter.municipalityCode())),
  COUNT_PEOPLE_IN_MUNICIPALITY(
      14,
      "Contar cuántas personas están registradas en un municipio.",
      List.of(QueryFilter.municipalityCode())),
  PEOPLE_IN_FOREIGN_COUNTRY(
      15,
      "Seleccionar a todas las personas de un país extranjero.",
      List.of(QueryFilter.text("pais", "Country of residence (e.g. Francia)"))),
  YOUNGEST_IN_MUNICIPALITY(
      18,
      "Encontrar la persona más joven registrada en un municipio.",
      List.of(QueryFilter.municipalityCode())),
  PEOPLE_LIVING_WHERE_REGISTERED(
      26,
      "Seleccionar todas las personas que residen en el mismo municipio en el que están censadas.",
      List.of());

  private final int number;
  private final String statement;
  private final List<QueryFilter> filters;

  CensusQuery(final int number, final String statement, final List<QueryFilter> filters) {
    this.number = number;
    this.statement = statement;
    this.filters = filters;
  }

  public int number() {
    return number;
  }

  public String statement() {
    return statement;
  }

  public List<QueryFilter> filters() {
    return filters;
  }

  public String title() {
    return "Consulta #" + number + ": " + statement;
  }

  public static CensusQuery fromNumber(final int number) {
    return Arrays.stream(values())
        .filter(query -> query.number == number)
        .findFirst()
        .orElseThrow(() -> CensusQueryNotFoundException.becauseNumberDoesNotExist(number));
  }

  /** Valida y normaliza los filtros digitados; el resultado conserva el orden de los filtros. */
  public Map<String, String> normalizeFilters(
      final Map<String, String> rawFilters, final LocalDate today) {
    final Map<String, String> normalized = new LinkedHashMap<>();
    for (final QueryFilter filter : filters) {
      final String rawValue = rawFilters == null ? null : rawFilters.get(filter.name());
      normalized.put(filter.name(), filter.normalize(rawValue, today));
    }
    return Collections.unmodifiableMap(normalized);
  }
}
