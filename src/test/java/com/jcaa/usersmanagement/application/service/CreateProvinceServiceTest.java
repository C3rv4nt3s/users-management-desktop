package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.port.out.SaveProvincePort;
import com.jcaa.usersmanagement.application.service.dto.command.CreateProvinceCommand;
import com.jcaa.usersmanagement.domain.exception.ProvinceAlreadyExistsException;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("CreateProvinceService")
@ExtendWith(MockitoExtension.class)
class CreateProvinceServiceTest {

  @Mock private SaveProvincePort saveProvincePort;
  @Mock private GetProvinceByIdPort getProvinceByIdPort;

  private CreateProvinceService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service =
          new CreateProvinceService(
              saveProvincePort, getProvinceByIdPort, validatorFactory.getValidator());
    }
  }

  private static ProvinceModel buildProvince(final String id, final String name) {
    return ProvinceModel.create(new ProvinceId(id), new ProvinceName(name));
  }

  @Test
  @DisplayName("execute() guarda la provincia cuando el id no existe")
  void shouldSaveProvinceWhenIdIsFree() {
    final ProvinceModel saved = buildProvince("13", "Ciudad Real");
    when(getProvinceByIdPort.getById(any())).thenReturn(Optional.empty());
    when(saveProvincePort.save(any())).thenReturn(saved);

    final ProvinceModel result = service.execute(new CreateProvinceCommand("13", "Ciudad Real"));

    final ArgumentCaptor<ProvinceModel> captor = ArgumentCaptor.forClass(ProvinceModel.class);
    verify(saveProvincePort).save(captor.capture());
    assertAll(
        () -> assertSame(saved, result),
        () -> assertEquals(new ProvinceId("13"), captor.getValue().getId()),
        () -> assertEquals(new ProvinceName("Ciudad Real"), captor.getValue().getName()));
  }

  @Test
  @DisplayName("execute() lanza ProvinceAlreadyExistsException cuando el id ya existe")
  void shouldThrowWhenIdAlreadyExists() {
    when(getProvinceByIdPort.getById(any()))
        .thenReturn(Optional.of(buildProvince("13", "Ciudad Real")));
    final CreateProvinceCommand command = new CreateProvinceCommand("13", "Ciudad Real");

    assertThrows(ProvinceAlreadyExistsException.class, () -> service.execute(command));
    verify(saveProvincePort, never()).save(any());
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException si el id no tiene 2 dígitos")
  void shouldThrowWhenIdFormatIsInvalid() {
    final CreateProvinceCommand command = new CreateProvinceCommand("1", "Ciudad Real");

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
    verifyNoInteractions(saveProvincePort, getProvinceByIdPort);
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException si el nombre es muy corto")
  void shouldThrowWhenNameIsTooShort() {
    final CreateProvinceCommand command = new CreateProvinceCommand("13", "Ci");

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
    verifyNoInteractions(saveProvincePort, getProvinceByIdPort);
  }
}
