package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.ConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests de CensusQueryRepositoryMySQL con JDBC simulado: verifican el SQL elegido, los parámetros
 * enlazados en el PreparedStatement, el mapeo genérico de columnas/filas y la traducción de
 * SQLException a PersistenceException (base remota caída).
 */
@DisplayName("CensusQueryRepositoryMySQL")
@ExtendWith(MockitoExtension.class)
class CensusQueryRepositoryMySQLTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-11-15T10:00:00Z"), ZoneOffset.UTC);

  @Mock private ConnectionProvider connectionProvider;
  @Mock private Connection connection;
  @Mock private PreparedStatement statement;
  @Mock private ResultSet resultSet;
  @Mock private ResultSetMetaData metaData;

  private CensusQueryRepositoryMySQL repository;

  @BeforeEach
  void setUp() {
    repository = new CensusQueryRepositoryMySQL(connectionProvider, CLOCK);
  }

  private void wireJdbc() throws SQLException {
    when(connectionProvider.getConnection()).thenReturn(connection);
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultSet);
    when(resultSet.getMetaData()).thenReturn(metaData);
  }

  @Test
  @DisplayName("Consulta #13: enlaza el código de municipio y mapea columnas y filas")
  void shouldBindMunicipalityAndMapRows() throws SQLException {
    wireJdbc();
    when(metaData.getColumnCount()).thenReturn(2);
    when(metaData.getColumnLabel(1)).thenReturn("id_persona");
    when(metaData.getColumnLabel(2)).thenReturn("nombres");
    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getString(1)).thenReturn("P001", "P003");
    when(resultSet.getString(2)).thenReturn("Ana", (String) null);

    final QueryResultModel result =
        repository.run(CensusQuery.PEOPLE_OF_MUNICIPALITY, Map.of("codigo_municipio", "13034"));

    verify(connection).prepareStatement(CensusQueryRepositoryMySQL.SQL_PEOPLE_OF_MUNICIPALITY);
    verify(statement).setString(1, "13034");
    verify(connection).close();
    assertAll(
        () -> assertEquals(List.of("id_persona", "nombres"), result.getColumns()),
        () -> assertEquals(List.of(List.of("P001", "Ana"), List.of("P003", "")), result.getRows()),
        () -> assertEquals(Map.of("codigo_municipio", "13034"), result.getFilters()),
        () -> assertEquals(LocalDateTime.of(2026, 11, 15, 10, 0), result.getExecutedAt()));
  }

  @Test
  @DisplayName("Consulta #4: enlaza la fecha de referencia como java.sql.Date")
  void shouldBindReferenceDateForAverageAge() throws SQLException {
    wireJdbc();
    when(resultSet.next()).thenReturn(false);

    repository.run(CensusQuery.AVERAGE_AGE, Map.of("fecha_referencia", "2026-11-15"));

    verify(statement).setDate(1, Date.valueOf("2026-11-15"));
  }

  @Test
  @DisplayName("Consulta #15: enlaza el país como parámetro")
  void shouldBindCountry() throws SQLException {
    wireJdbc();
    when(resultSet.next()).thenReturn(false);

    repository.run(CensusQuery.PEOPLE_IN_FOREIGN_COUNTRY, Map.of("pais", "Francia"));

    verify(statement).setString(1, "Francia");
  }

  @Test
  @DisplayName("Consulta #18: enlaza el municipio en la consulta y en la subconsulta")
  void shouldBindMunicipalityTwiceForYoungest() throws SQLException {
    wireJdbc();
    when(resultSet.next()).thenReturn(false);

    repository.run(CensusQuery.YOUNGEST_IN_MUNICIPALITY, Map.of("codigo_municipio", "28079"));

    verify(statement).setString(1, "28079");
    verify(statement).setString(2, "28079");
  }

  @Test
  @DisplayName("Consulta #26: no enlaza parámetros")
  void shouldNotBindParametersForPeopleLivingWhereRegistered() throws SQLException {
    wireJdbc();
    when(resultSet.next()).thenReturn(false);

    final QueryResultModel result = repository.run(CensusQuery.PEOPLE_LIVING_WHERE_REGISTERED, Map.of());

    verify(statement, never()).setString(anyInt(), anyString());
    assertEquals(0, result.recordCount());
  }

  @ParameterizedTest
  @EnumSource(CensusQuery.class)
  @DisplayName("Cada SQL tiene tantos '?' como parámetros enlaza el adaptador")
  void shouldHaveOnePlaceholderPerParameter(final CensusQuery query) {
    final long placeholders = CensusQueryRepositoryMySQL.sqlFor(query).chars().filter(c -> c == '?').count();
    final long expected =
        switch (query) {
          case PEOPLE_LIVING_WHERE_REGISTERED -> 0;
          case YOUNGEST_IN_MUNICIPALITY -> 2;
          default -> 1;
        };

    assertEquals(expected, placeholders);
  }

  @Test
  @DisplayName("Si la consulta falla, lanza PersistenceException y cierra la conexión")
  void shouldTranslateSqlExceptionAndCloseConnection() throws SQLException {
    when(connectionProvider.getConnection()).thenReturn(connection);
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeQuery()).thenThrow(new SQLException("Communications link failure"));
    final Map<String, String> filters = Map.of("codigo_municipio", "13034");

    final PersistenceException exception =
        assertThrows(
            PersistenceException.class,
            () -> repository.run(CensusQuery.COUNT_PEOPLE_IN_MUNICIPALITY, filters));

    assertTrue(exception.getMessage().contains("#14"));
    verify(connection).close();
  }

  @Test
  @DisplayName("Si la base remota no responde al conectar, lanza PersistenceException")
  void shouldTranslateConnectionFailure() throws SQLException {
    when(connectionProvider.getConnection()).thenThrow(new SQLException("Connect timed out"));
    final Map<String, String> filters = Map.of();

    assertThrows(
        PersistenceException.class,
        () -> repository.run(CensusQuery.PEOPLE_LIVING_WHERE_REGISTERED, filters));
  }
}
