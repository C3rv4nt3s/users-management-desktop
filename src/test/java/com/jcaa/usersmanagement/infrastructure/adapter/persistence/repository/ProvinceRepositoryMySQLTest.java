package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for ProvinceRepositoryMySQL. The JDBC objects are mocked: they verify the SQL parameters
 * bound, the mapping of rows and the translation of SQLException into PersistenceException.
 */
@DisplayName("ProvinceRepositoryMySQL")
@ExtendWith(MockitoExtension.class)
class ProvinceRepositoryMySQLTest {

  private static final String ID = "13";
  private static final String NAME = "Ciudad Real";

  @Mock private Connection connection;
  @Mock private PreparedStatement statement;
  @Mock private ResultSet resultSet;

  private ProvinceRepositoryMySQL repository;
  private ProvinceModel provinceModel;
  private ProvinceId provinceId;

  @BeforeEach
  void setUp() {
    repository = new ProvinceRepositoryMySQL(connection);
    provinceId = new ProvinceId(ID);
    provinceModel = new ProvinceModel(provinceId, new ProvinceName(NAME));
  }

  private void configureStatementAndResultSet() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultSet);
  }

  private void configureResultSetRow() throws SQLException {
    when(resultSet.getString("codigo_provincia")).thenReturn(ID);
    when(resultSet.getString("nombre_provincia")).thenReturn(NAME);
  }

  // ── save()

  @Test
  @DisplayName("save() executes INSERT and returns the persisted province fetched by id")
  void shouldSaveProvinceAndReturnById() throws SQLException {
    configureStatementAndResultSet();
    when(resultSet.next()).thenReturn(true);
    configureResultSetRow();

    final ProvinceModel result = repository.save(provinceModel);

    verify(statement, times(2)).setString(1, ID); // INSERT y SELECT que recarga la fila
    verify(statement).setString(2, NAME);
    verify(statement).executeUpdate();
    assertAll(
        () -> assertEquals(ID, result.getId().value()),
        () -> assertEquals(NAME, result.getName().value()));
  }

  @Test
  @DisplayName("save() throws PersistenceException when INSERT raises SQLException")
  void shouldThrowPersistenceExceptionWhenInsertFails() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeUpdate()).thenThrow(new SQLException("Insert failed"));

    assertThrows(PersistenceException.class, () -> repository.save(provinceModel));
  }

  @Test
  @DisplayName("save() throws ProvinceNotFoundException when the saved province cannot be found")
  void shouldThrowProvinceNotFoundExceptionWhenNotFoundAfterSave() throws SQLException {
    configureStatementAndResultSet();
    when(resultSet.next()).thenReturn(false);

    assertThrows(ProvinceNotFoundException.class, () -> repository.save(provinceModel));
  }

  // ── getById()

  @Test
  @DisplayName("getById() returns the province when the row exists")
  void shouldReturnProvinceWhenRowExists() throws SQLException {
    configureStatementAndResultSet();
    when(resultSet.next()).thenReturn(true);
    configureResultSetRow();

    final Optional<ProvinceModel> result = repository.getById(provinceId);

    verify(statement).setString(1, ID);
    assertAll(
        () -> assertTrue(result.isPresent()),
        () -> assertEquals(NAME, result.orElseThrow().getName().value()));
  }

  @Test
  @DisplayName("getById() returns empty when no row matches")
  void shouldReturnEmptyWhenNoRowMatches() throws SQLException {
    configureStatementAndResultSet();
    when(resultSet.next()).thenReturn(false);

    assertTrue(repository.getById(provinceId).isEmpty());
  }

  @Test
  @DisplayName("getById() throws PersistenceException when the query raises SQLException")
  void shouldThrowPersistenceExceptionWhenFindByIdFails() throws SQLException {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("Select failed"));

    assertThrows(PersistenceException.class, () -> repository.getById(provinceId));
  }

  // ── getAll()

  @Test
  @DisplayName("getAll() maps every row returned by the query")
  void shouldReturnAllProvinces() throws SQLException {
    configureStatementAndResultSet();
    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getString("codigo_provincia")).thenReturn("13", "28");
    when(resultSet.getString("nombre_provincia")).thenReturn("Ciudad Real", "Madrid");

    final List<ProvinceModel> result = repository.getAll();

    assertAll(
        () -> assertEquals(2, result.size()),
        () -> assertEquals("13", result.get(0).getId().value()),
        () -> assertEquals("Madrid", result.get(1).getName().value()));
  }

  @Test
  @DisplayName("getAll() returns an empty list when the table is empty")
  void shouldReturnEmptyListWhenTableIsEmpty() throws SQLException {
    configureStatementAndResultSet();
    when(resultSet.next()).thenReturn(false);

    assertTrue(repository.getAll().isEmpty());
  }

  @Test
  @DisplayName("getAll() throws PersistenceException when the query raises SQLException")
  void shouldThrowPersistenceExceptionWhenFindAllFails() throws SQLException {
    when(connection.prepareStatement(anyString())).thenThrow(new SQLException("Select failed"));

    assertThrows(PersistenceException.class, () -> repository.getAll());
  }

  // ── update()

  @Test
  @DisplayName("update() executes UPDATE (name, id) and returns the refreshed province")
  void shouldUpdateProvinceAndReturnById() throws SQLException {
    configureStatementAndResultSet();
    when(resultSet.next()).thenReturn(true);
    configureResultSetRow();

    final ProvinceModel result = repository.update(provinceModel);

    verify(statement).setString(1, NAME);
    verify(statement).setString(2, ID);
    verify(statement).executeUpdate();
    assertEquals(ID, result.getId().value());
  }

  @Test
  @DisplayName("update() throws PersistenceException when UPDATE raises SQLException")
  void shouldThrowPersistenceExceptionWhenUpdateFails() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeUpdate()).thenThrow(new SQLException("Update failed"));

    assertThrows(PersistenceException.class, () -> repository.update(provinceModel));
  }

  // ── delete()

  @Test
  @DisplayName("delete() executes DELETE with the province id")
  void shouldDeleteProvince() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);

    repository.delete(provinceId);

    verify(statement).setString(1, ID);
    verify(statement).executeUpdate();
  }

  @Test
  @DisplayName("delete() throws PersistenceException when DELETE raises SQLException")
  void shouldThrowPersistenceExceptionWhenDeleteFails() throws SQLException {
    when(connection.prepareStatement(anyString())).thenReturn(statement);
    when(statement.executeUpdate()).thenThrow(new SQLException("Delete failed"));

    assertThrows(PersistenceException.class, () -> repository.delete(provinceId));
  }
}
