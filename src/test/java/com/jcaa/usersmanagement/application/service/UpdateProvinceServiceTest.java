package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.port.out.UpdateProvincePort;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateProvinceCommand;
import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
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

@DisplayName("UpdateProvinceService")
@ExtendWith(MockitoExtension.class)
class UpdateProvinceServiceTest {

  @Mock private UpdateProvincePort updateProvincePort;
  @Mock private GetProvinceByIdPort getProvinceByIdPort;

  private UpdateProvinceService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service =
          new UpdateProvinceService(
              updateProvincePort, getProvinceByIdPort, validatorFactory.getValidator());
    }
  }

  private static ProvinceModel buildProvince(final String id, final String name) {
    return ProvinceModel.create(new ProvinceId(id), new ProvinceName(name));
  }

  @Test
  @DisplayName("execute() actualiza la provincia cuando existe")
  void shouldUpdateProvinceWhenExists() {
    final ProvinceModel updated = buildProvince("13", "Ciudad Real Norte");
    when(getProvinceByIdPort.getById(any()))
        .thenReturn(Optional.of(buildProvince("13", "Ciudad Real")));
    when(updateProvincePort.update(any())).thenReturn(updated);

    final ProvinceModel result =
        service.execute(new UpdateProvinceCommand("13", "Ciudad Real Norte"));

    final ArgumentCaptor<ProvinceModel> captor = ArgumentCaptor.forClass(ProvinceModel.class);
    verify(updateProvincePort).update(captor.capture());
    assertAll(
        () -> assertSame(updated, result),
        () -> assertEquals(new ProvinceId("13"), captor.getValue().getId()),
        () -> assertEquals(new ProvinceName("Ciudad Real Norte"), captor.getValue().getName()));
  }

  @Test
  @DisplayName("execute() lanza ProvinceNotFoundException cuando el id no existe")
  void shouldThrowWhenProvinceNotFound() {
    when(getProvinceByIdPort.getById(any())).thenReturn(Optional.empty());
    final UpdateProvinceCommand command = new UpdateProvinceCommand("99", "No Existe");

    assertThrows(ProvinceNotFoundException.class, () -> service.execute(command));
    verify(updateProvincePort, never()).update(any());
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException cuando el nombre es muy corto")
  void shouldThrowWhenCommandIsInvalid() {
    final UpdateProvinceCommand command = new UpdateProvinceCommand("13", "Ci");

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
    verifyNoInteractions(updateProvincePort, getProvinceByIdPort);
  }
}
