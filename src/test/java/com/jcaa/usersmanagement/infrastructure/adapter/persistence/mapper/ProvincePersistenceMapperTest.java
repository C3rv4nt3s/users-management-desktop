package com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.dto.ProvincePersistenceDto;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.entity.ProvinceEntity;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ProvincePersistenceMapper")
@ExtendWith(MockitoExtension.class)
class ProvincePersistenceMapperTest {

  private static final String ID = "13";
  private static final String NAME = "Ciudad Real";

  @Mock private ResultSet resultSet;

  @Test
  @DisplayName("fromModelToDto() maps id and name")
  void shouldMapModelToDto() {
    final ProvinceModel model = new ProvinceModel(new ProvinceId(ID), new ProvinceName(NAME));

    final ProvincePersistenceDto result = ProvincePersistenceMapper.fromModelToDto(model);

    assertAll(
        "fromModelToDto()",
        () -> assertEquals(ID, result.id(), "id"),
        () -> assertEquals(NAME, result.name(), "name"));
  }

  @Test
  @DisplayName("fromEntityToModel() builds a ProvinceModel from the entity")
  void shouldMapEntityToModel() {
    final ProvinceModel result =
        ProvincePersistenceMapper.fromEntityToModel(new ProvinceEntity(ID, NAME));

    assertAll(
        "fromEntityToModel()",
        () -> assertEquals(ID, result.getId().value(), "id"),
        () -> assertEquals(NAME, result.getName().value(), "name"));
  }

  @Test
  @DisplayName("fromResultSetToEntity() reads the MR columns codigo_provincia and nombre_provincia")
  void shouldMapResultSetToEntity() throws SQLException {
    when(resultSet.getString("codigo_provincia")).thenReturn(ID);
    when(resultSet.getString("nombre_provincia")).thenReturn(NAME);

    final ProvinceEntity result = ProvincePersistenceMapper.fromResultSetToEntity(resultSet);

    assertEquals(new ProvinceEntity(ID, NAME), result);
  }

  @Test
  @DisplayName("fromResultSetToEntity() propagates SQLException")
  void shouldPropagateSqlExceptionWhenReadingEntity() throws SQLException {
    when(resultSet.getString("codigo_provincia")).thenThrow(new SQLException("column error"));

    assertThrows(SQLException.class, () -> ProvincePersistenceMapper.fromResultSetToEntity(resultSet));
  }

  @Test
  @DisplayName("fromResultSetToModelList() returns an empty list when there are no rows")
  void shouldReturnEmptyListWhenNoRows() throws SQLException {
    when(resultSet.next()).thenReturn(false);

    assertTrue(ProvincePersistenceMapper.fromResultSetToModelList(resultSet).isEmpty());
  }

  @Test
  @DisplayName("fromResultSetToModelList() maps every row in order")
  void shouldMapEveryRowInOrder() throws SQLException {
    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getString("codigo_provincia")).thenReturn("13", "28");
    when(resultSet.getString("nombre_provincia")).thenReturn("Ciudad Real", "Madrid");

    final List<ProvinceModel> result = ProvincePersistenceMapper.fromResultSetToModelList(resultSet);

    assertAll(
        "two rows",
        () -> assertEquals(2, result.size(), "size"),
        () -> assertEquals("13", result.get(0).getId().value(), "first id"),
        () -> assertEquals("Madrid", result.get(1).getName().value(), "second name"));
  }

  @Test
  @DisplayName("fromResultSetToModelList() propagates SQLException raised while iterating")
  void shouldPropagateSqlExceptionWhileIterating() throws SQLException {
    when(resultSet.next()).thenThrow(new SQLException("cursor error"));

    assertThrows(
        SQLException.class, () -> ProvincePersistenceMapper.fromResultSetToModelList(resultSet));
  }
}
