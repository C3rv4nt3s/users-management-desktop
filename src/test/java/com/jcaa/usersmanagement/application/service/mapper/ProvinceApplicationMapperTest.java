package com.jcaa.usersmanagement.application.service.mapper;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.application.service.dto.command.CreateProvinceCommand;
import com.jcaa.usersmanagement.domain.exception.InvalidProvinceIdException;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ProvinceApplicationMapper")
class ProvinceApplicationMapperTest {

  @Test
  @DisplayName("fromCreateCommandToModel() convierte el command a un modelo de dominio")
  void shouldMapCreateCommandToModel() {
    final ProvinceModel model =
        ProvinceApplicationMapper.fromCreateCommandToModel(new CreateProvinceCommand("13", "Ciudad Real"));

    assertAll(
        () -> assertEquals(new ProvinceId("13"), model.getId()),
        () -> assertEquals(new ProvinceName("Ciudad Real"), model.getName()));
  }

  @Test
  @DisplayName("fromCreateCommandToModel() lanza excepción de dominio si el id es inválido")
  void shouldThrowWhenCreateCommandHasInvalidId() {
    final CreateProvinceCommand command = new CreateProvinceCommand("abc", "Ciudad Real");

    assertThrows(
        InvalidProvinceIdException.class,
        () -> ProvinceApplicationMapper.fromCreateCommandToModel(command));
  }
}
