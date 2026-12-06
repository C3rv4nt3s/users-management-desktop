package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.RunCensusQueryPort;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.ConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Adaptador de salida JDBC (sin ORM) que ejecuta las consultas del CEA sobre el Modelo Relacional
 * del Censo. Todos los valores ingresados por el usuario viajan como parámetros de un
 * PreparedStatement; nunca se concatenan en el SQL.
 */
@RequiredArgsConstructor
public final class CensusQueryRepositoryMySQL implements RunCensusQueryPort {

  // SQL de las consultas del CEA. Los '?' son parámetros del PreparedStatement.
  // Para la población de derecho se recorre persona → empadronamiento → tramo → manzana → distrito → municipio.
  static final String SQL_AVERAGE_AGE =
      "SELECT ROUND(AVG(TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, ?)), 1) AS edad_promedio, "
          + "       COUNT(*) AS total_personas "
          + "FROM personas p";

  static final String SQL_PEOPLE_OF_MUNICIPALITY =
      "SELECT p.id_persona, p.nombres, p.apellidos, p.fecha_nacimiento, p.sexo, m.nombre_municipio "
          + "FROM personas p "
          + "JOIN empadronamiento e ON e.id_persona = p.id_persona "
          + "JOIN tramos_calle t ON t.id_tramo = e.id_tramo "
          + "JOIN manzanas mz ON mz.id_manzana = t.id_manzana "
          + "JOIN distritos d ON d.id_distrito = mz.id_distrito "
          + "JOIN municipios m ON m.codigo_municipio = d.codigo_municipio "
          + "WHERE m.codigo_municipio = ? "
          + "ORDER BY p.apellidos, p.nombres";

  static final String SQL_COUNT_PEOPLE_IN_MUNICIPALITY =
      "SELECT m.codigo_municipio, m.nombre_municipio, COUNT(e.id_persona) AS total_personas "
          + "FROM municipios m "
          + "LEFT JOIN distritos d ON d.codigo_municipio = m.codigo_municipio "
          + "LEFT JOIN manzanas mz ON mz.id_distrito = d.id_distrito "
          + "LEFT JOIN tramos_calle t ON t.id_manzana = mz.id_manzana "
          + "LEFT JOIN empadronamiento e ON e.id_tramo = t.id_tramo "
          + "WHERE m.codigo_municipio = ? "
          + "GROUP BY m.codigo_municipio, m.nombre_municipio";

  static final String SQL_PEOPLE_IN_FOREIGN_COUNTRY =
      "SELECT p.id_persona, p.nombres, p.apellidos, r.pais_extranjero, r.calle, r.numero, r.fecha_inicio "
          + "FROM personas p "
          + "JOIN residencia r ON r.id_persona = p.id_persona "
          + "WHERE LOWER(r.pais_extranjero) = LOWER(?) "
          + "ORDER BY p.apellidos, p.nombres";

  static final String SQL_YOUNGEST_IN_MUNICIPALITY =
      "SELECT p.id_persona, p.nombres, p.apellidos, p.fecha_nacimiento, m.nombre_municipio "
          + "FROM personas p "
          + "JOIN empadronamiento e ON e.id_persona = p.id_persona "
          + "JOIN tramos_calle t ON t.id_tramo = e.id_tramo "
          + "JOIN manzanas mz ON mz.id_manzana = t.id_manzana "
          + "JOIN distritos d ON d.id_distrito = mz.id_distrito "
          + "JOIN municipios m ON m.codigo_municipio = d.codigo_municipio "
          + "WHERE m.codigo_municipio = ? "
          + "  AND p.fecha_nacimiento = ( "
          + "      SELECT MAX(p2.fecha_nacimiento) "
          + "      FROM personas p2 "
          + "      JOIN empadronamiento e2 ON e2.id_persona = p2.id_persona "
          + "      JOIN tramos_calle t2 ON t2.id_tramo = e2.id_tramo "
          + "      JOIN manzanas mz2 ON mz2.id_manzana = t2.id_manzana "
          + "      JOIN distritos d2 ON d2.id_distrito = mz2.id_distrito "
          + "      WHERE d2.codigo_municipio = ?) "
          + "ORDER BY p.apellidos, p.nombres";

  static final String SQL_PEOPLE_LIVING_WHERE_REGISTERED =
      "SELECT p.id_persona, p.nombres, p.apellidos, m.nombre_municipio, r.calle, r.numero "
          + "FROM personas p "
          + "JOIN empadronamiento e ON e.id_persona = p.id_persona "
          + "JOIN tramos_calle t ON t.id_tramo = e.id_tramo "
          + "JOIN manzanas mz ON mz.id_manzana = t.id_manzana "
          + "JOIN distritos d ON d.id_distrito = mz.id_distrito "
          + "JOIN municipios m ON m.codigo_municipio = d.codigo_municipio "
          + "JOIN residencia r ON r.id_persona = p.id_persona AND r.codigo_municipio = m.codigo_municipio "
          + "ORDER BY m.nombre_municipio, p.apellidos, p.nombres";

  private static final String FILTER_MUNICIPALITY = "codigo_municipio";
  private static final String FILTER_COUNTRY = "pais";
  private static final String FILTER_REFERENCE_DATE = "fecha_referencia";

  private final ConnectionProvider connectionProvider;
  private final Clock clock;

  @Override
  public QueryResultModel run(final CensusQuery query, final Map<String, String> filters) {
    try (final Connection connection = connectionProvider.getConnection();
        final PreparedStatement statement = connection.prepareStatement(sqlFor(query))) {
      bindParameters(query, filters, statement);
      try (final ResultSet resultSet = statement.executeQuery()) {
        return toResult(query, filters, resultSet);
      }
    } catch (final SQLException exception) {
      throw PersistenceException.becauseCensusQueryFailed(query.number(), exception);
    }
  }

  static String sqlFor(final CensusQuery query) {
    return switch (query) {
      case AVERAGE_AGE -> SQL_AVERAGE_AGE;
      case PEOPLE_OF_MUNICIPALITY -> SQL_PEOPLE_OF_MUNICIPALITY;
      case COUNT_PEOPLE_IN_MUNICIPALITY -> SQL_COUNT_PEOPLE_IN_MUNICIPALITY;
      case PEOPLE_IN_FOREIGN_COUNTRY -> SQL_PEOPLE_IN_FOREIGN_COUNTRY;
      case YOUNGEST_IN_MUNICIPALITY -> SQL_YOUNGEST_IN_MUNICIPALITY;
      case PEOPLE_LIVING_WHERE_REGISTERED -> SQL_PEOPLE_LIVING_WHERE_REGISTERED;
    };
  }

  private static void bindParameters(
      final CensusQuery query, final Map<String, String> filters, final PreparedStatement statement)
      throws SQLException {
    switch (query) {
      case AVERAGE_AGE ->
          statement.setDate(1, Date.valueOf(filters.get(FILTER_REFERENCE_DATE)));
      case PEOPLE_OF_MUNICIPALITY, COUNT_PEOPLE_IN_MUNICIPALITY ->
          statement.setString(1, filters.get(FILTER_MUNICIPALITY));
      case PEOPLE_IN_FOREIGN_COUNTRY -> statement.setString(1, filters.get(FILTER_COUNTRY));
      case YOUNGEST_IN_MUNICIPALITY -> {
        statement.setString(1, filters.get(FILTER_MUNICIPALITY));
        statement.setString(2, filters.get(FILTER_MUNICIPALITY));
      }
      case PEOPLE_LIVING_WHERE_REGISTERED -> {
        // Sin parámetros: cruza empadronamiento y residencia.
      }
    }
  }

  private QueryResultModel toResult(
      final CensusQuery query, final Map<String, String> filters, final ResultSet resultSet)
      throws SQLException {
    final ResultSetMetaData metaData = resultSet.getMetaData();
    final int columnCount = metaData.getColumnCount();
    final List<String> columns = new ArrayList<>(columnCount);
    for (int column = 1; column <= columnCount; column++) {
      columns.add(metaData.getColumnLabel(column));
    }
    final List<List<String>> rows = new ArrayList<>();
    while (resultSet.next()) {
      final List<String> row = new ArrayList<>(columnCount);
      for (int column = 1; column <= columnCount; column++) {
        final String value = resultSet.getString(column);
        row.add(value == null ? "" : value);
      }
      rows.add(row);
    }
    return new QueryResultModel(query, filters, columns, rows, LocalDateTime.now(clock));
  }
}
