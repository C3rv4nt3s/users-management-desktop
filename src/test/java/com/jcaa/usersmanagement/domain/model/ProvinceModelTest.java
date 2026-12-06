package com.jcaa.usersmanagement.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.valueobject.MunicipalityId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ProvinceModel")
class ProvinceModelTest {

  private final ProvinceId provinceId = new ProvinceId("13");
  private final ProvinceName provinceName = new ProvinceName("Ciudad Real");

  @Test
  @DisplayName("create() debe preservar todos los campos recibidos")
  void shouldCreateProvinceAndPreserveAllFields() {
    final ProvinceModel model = ProvinceModel.create(provinceId, provinceName);

    assertAll(
        "create() factory",
        () -> assertSame(provinceId, model.getId(), "id debe preservarse"),
        () -> assertSame(provinceName, model.getName(), "name debe preservarse"));
  }

  @Test
  @DisplayName("includes() es true cuando el municipio pertenece a la provincia (prefijo del id)")
  void shouldIncludeMunicipalityOfTheSameProvince() {
    assertTrue(ProvinceModel.create(provinceId, provinceName).includes(new MunicipalityId("13034")));
  }

  @Test
  @DisplayName("includes() es false cuando el municipio es de otra provincia")
  void shouldNotIncludeMunicipalityOfAnotherProvince() {
    assertFalse(ProvinceModel.create(provinceId, provinceName).includes(new MunicipalityId("28079")));
  }

  @Test
  @DisplayName("Dos modelos con los mismos valores son iguales")
  void shouldBeEqualWhenAllFieldsAreEqual() {
    assertEquals(
        ProvinceModel.create(provinceId, provinceName),
        ProvinceModel.create(new ProvinceId("13"), new ProvinceName("Ciudad Real")));
  }
}
