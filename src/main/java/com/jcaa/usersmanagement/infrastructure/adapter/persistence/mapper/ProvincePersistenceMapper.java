package com.jcaa.usersmanagement.infrastructure.adapter.persistence.mapper;

import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.dto.ProvincePersistenceDto;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.entity.ProvinceEntity;
import lombok.experimental.UtilityClass;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Traduce entre el modelo de dominio y las filas de la tabla {@code provincias} del Modelo
 * Relacional (columnas {@code codigo_provincia} y {@code nombre_provincia}).
 */
@UtilityClass
public class ProvincePersistenceMapper {

  public ProvincePersistenceDto fromModelToDto(final ProvinceModel province) {
    return new ProvincePersistenceDto(province.getId().value(), province.getName().value());
  }

  public ProvinceEntity fromResultSetToEntity(final ResultSet resultSet) throws SQLException {
    return new ProvinceEntity(
        resultSet.getString("codigo_provincia"), resultSet.getString("nombre_provincia"));
  }

  public ProvinceModel fromEntityToModel(final ProvinceEntity entity) {
    return new ProvinceModel(new ProvinceId(entity.id()), new ProvinceName(entity.name()));
  }

  public ProvinceModel fromResultSetToModel(final ResultSet resultSet) throws SQLException {
    return fromEntityToModel(fromResultSetToEntity(resultSet));
  }

  public List<ProvinceModel> fromResultSetToModelList(final ResultSet resultSet)
      throws SQLException {
    final List<ProvinceModel> provinces = new ArrayList<>();
    while (resultSet.next()) {
      provinces.add(fromResultSetToModel(resultSet));
    }
    return provinces;
  }
}
