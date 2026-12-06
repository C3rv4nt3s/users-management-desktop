package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.exception.InvalidMunicipalityIdException;
import com.jcaa.usersmanagement.domain.exception.InvalidQueryFilterException;
import com.jcaa.usersmanagement.domain.valueobject.MunicipalityId;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Filtro que recibe una consulta del Censo. Sabe validar y normalizar el valor que digita el
 * usuario, de modo que al adaptador JDBC solo llegan valores correctos (que luego se envían como
 * parámetros de un PreparedStatement, nunca concatenados en el SQL).
 */
public record QueryFilter(String name, String label, Type type, boolean required) {

  private static final int MAX_TEXT_LENGTH = 80;

  public enum Type {
    MUNICIPALITY_CODE,
    TEXT,
    DATE
  }

  public static QueryFilter municipalityCode() {
    return new QueryFilter(
        "codigo_municipio", "Municipality code (5 digits, e.g. 13034)", Type.MUNICIPALITY_CODE, true);
  }

  public static QueryFilter text(final String name, final String label) {
    return new QueryFilter(name, label, Type.TEXT, true);
  }

  public static QueryFilter optionalDate(final String name, final String label) {
    return new QueryFilter(name, label, Type.DATE, false);
  }

  /**
   * Valida el valor digitado. Si el filtro es opcional y viene vacío, una fecha toma el valor de
   * {@code today}.
   */
  public String normalize(final String rawValue, final LocalDate today) {
    final String value = rawValue == null ? "" : rawValue.trim();
    if (value.isEmpty()) {
      if (required) {
        throw InvalidQueryFilterException.becauseRequiredFilterIsMissing(name);
      }
      return type == Type.DATE ? today.toString() : "";
    }
    return switch (type) {
      case MUNICIPALITY_CODE -> normalizeMunicipalityCode(value);
      case TEXT -> normalizeText(value);
      case DATE -> normalizeDate(value);
    };
  }

  private static String normalizeMunicipalityCode(final String value) {
    try {
      return new MunicipalityId(value).value();
    } catch (final InvalidMunicipalityIdException exception) {
      throw InvalidQueryFilterException.becauseMunicipalityCodeIsInvalid(value);
    }
  }

  private String normalizeText(final String value) {
    if (value.length() > MAX_TEXT_LENGTH) {
      throw InvalidQueryFilterException.becauseValueIsTooLong(name, MAX_TEXT_LENGTH);
    }
    return value;
  }

  private static String normalizeDate(final String value) {
    try {
      return LocalDate.parse(value).toString();
    } catch (final DateTimeParseException exception) {
      throw InvalidQueryFilterException.becauseDateIsInvalid(value);
    }
  }
}
