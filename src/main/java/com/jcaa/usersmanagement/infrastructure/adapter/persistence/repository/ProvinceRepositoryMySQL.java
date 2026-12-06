package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.DeleteProvincePort;
import com.jcaa.usersmanagement.application.port.out.GetAllProvincesPort;
import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.port.out.SaveProvincePort;
import com.jcaa.usersmanagement.application.port.out.UpdateProvincePort;
import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.dto.ProvincePersistenceDto;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper.ProvincePersistenceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de salida MySQL para Province: implementa los puertos de salida con JDBC puro
 * (PreparedStatement), sin ORM, sobre la tabla {@code provincias} del Modelo Relacional. Recibe la
 * conexión por constructor, igual que UserRepositoryMySQL.
 */
@Log
@RequiredArgsConstructor
public final class ProvinceRepositoryMySQL
    implements SaveProvincePort,
        GetProvinceByIdPort,
        GetAllProvincesPort,
        UpdateProvincePort,
        DeleteProvincePort {

  private static final String SQL_INSERT =
      "INSERT INTO provincias (codigo_provincia, nombre_provincia) VALUES (?, ?)";

  private static final String SQL_SELECT_BY_ID =
      "SELECT codigo_provincia, nombre_provincia FROM provincias WHERE codigo_provincia = ? LIMIT 1";

  private static final String SQL_SELECT_ALL =
      "SELECT codigo_provincia, nombre_provincia FROM provincias ORDER BY nombre_provincia ASC";

  private static final String SQL_UPDATE =
      "UPDATE provincias SET nombre_provincia = ? WHERE codigo_provincia = ?";

  private static final String SQL_DELETE = "DELETE FROM provincias WHERE codigo_provincia = ?";

  private final Connection connection;

  @Override
  public ProvinceModel save(final ProvinceModel province) {
    final ProvincePersistenceDto dto = ProvincePersistenceMapper.fromModelToDto(province);
    executeSave(dto);
    return findByIdOrFail(province.getId());
  }

  @Override
  public Optional<ProvinceModel> getById(final ProvinceId provinceId) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_ID)) {
      statement.setString(1, provinceId.value());
      final ResultSet resultSet = statement.executeQuery();
      if (!resultSet.next()) {
        return Optional.empty();
      }
      return Optional.of(ProvincePersistenceMapper.fromResultSetToModel(resultSet));
    } catch (final SQLException exception) {
      throw PersistenceException.becauseProvinceFindByIdFailed(provinceId.value(), exception);
    }
  }

  @Override
  public List<ProvinceModel> getAll() {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_SELECT_ALL)) {
      final ResultSet resultSet = statement.executeQuery();
      return ProvincePersistenceMapper.fromResultSetToModelList(resultSet);
    } catch (final SQLException exception) {
      throw PersistenceException.becauseProvinceFindAllFailed(exception);
    }
  }

  @Override
  public ProvinceModel update(final ProvinceModel province) {
    final ProvincePersistenceDto dto = ProvincePersistenceMapper.fromModelToDto(province);
    executeUpdate(dto);
    return findByIdOrFail(province.getId());
  }

  @Override
  public void delete(final ProvinceId provinceId) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
      statement.setString(1, provinceId.value());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw PersistenceException.becauseProvinceDeleteFailed(provinceId.value(), exception);
    }
  }

  private void executeSave(final ProvincePersistenceDto dto) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
      statement.setString(1, dto.id());
      statement.setString(2, dto.name());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw PersistenceException.becauseProvinceSaveFailed(dto.id(), exception);
    }
  }

  private void executeUpdate(final ProvincePersistenceDto dto) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
      statement.setString(1, dto.name());
      statement.setString(2, dto.id());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw PersistenceException.becauseProvinceUpdateFailed(dto.id(), exception);
    }
  }

  private ProvinceModel findByIdOrFail(final ProvinceId provinceId) {
    return getById(provinceId)
        .orElseThrow(() -> ProvinceNotFoundException.becauseIdWasNotFound(provinceId.value()));
  }
}
