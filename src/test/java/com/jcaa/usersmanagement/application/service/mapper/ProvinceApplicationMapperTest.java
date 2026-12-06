package com.jcaa.usersmanagement.application.service.mapper;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.application.service.dto.command.CreateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.query.GetProvinceByIdQuery;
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

  @Test
  @DisplayName("fromGetProvinceByIdQueryToProvinceId() retorna el ProvinceId")
  void shouldMapGetByIdQueryToProvinceId() {
    assertEquals(
        new ProvinceId("13"),
        ProvinceApplicationMapper.fromGetProvinceByIdQueryToProvinceId(new GetProvinceByIdQuery("13")));
  }

  @Test
  @DisplayName("fromUpdateCommandToModel() convierte el command a un modelo de dominio")
  void shouldMapUpdateCommandToModel() {
    final ProvinceModel model =
        ProvinceApplicationMapper.fromUpdateCommandToModel(
            new UpdateProvinceCommand("13", "Ciudad Real Norte"));

    assertAll(
        () -> assertEquals(new ProvinceId("13"), model.getId()),
        () -> assertEquals(new ProvinceName("Ciudad Real Norte"), model.getName()));
  }

  @Test
  @DisplayName("fromDeleteCommandToProvinceId() retorna el ProvinceId")
  void shouldMapDeleteCommandToProvinceId() {
    assertEquals(
        new ProvinceId("13"),
        ProvinceApplicationMapper.fromDeleteCommandToProvinceId(new DeleteProvinceCommand("13")));
  }
}
