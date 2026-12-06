package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.DeleteProvincePort;
import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteProvinceCommand;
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

@DisplayName("DeleteProvinceService")
@ExtendWith(MockitoExtension.class)
class DeleteProvinceServiceTest {

  @Mock private DeleteProvincePort deleteProvincePort;
  @Mock private GetProvinceByIdPort getProvinceByIdPort;

  private DeleteProvinceService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service =
          new DeleteProvinceService(
              deleteProvincePort, getProvinceByIdPort, validatorFactory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() invoca deleteProvincePort cuando la provincia existe")
  void shouldDeleteWhenProvinceExists() {
    final ProvinceModel existing =
        ProvinceModel.create(new ProvinceId("13"), new ProvinceName("Ciudad Real"));
    when(getProvinceByIdPort.getById(any())).thenReturn(Optional.of(existing));

    service.execute(new DeleteProvinceCommand("13"));

    verify(deleteProvincePort).delete(new ProvinceId("13"));
  }

  @Test
  @DisplayName("execute() lanza ProvinceNotFoundException cuando el id no existe")
  void shouldThrowWhenProvinceNotFound() {
    when(getProvinceByIdPort.getById(any())).thenReturn(Optional.empty());
    final DeleteProvinceCommand command = new DeleteProvinceCommand("99");

    assertThrows(ProvinceNotFoundException.class, () -> service.execute(command));
    verify(deleteProvincePort, never()).delete(any());
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException cuando el id está en blanco")
  void shouldThrowWhenCommandIsInvalid() {
    final DeleteProvinceCommand command = new DeleteProvinceCommand("  ");

    assertThrows(ConstraintViolationException.class, () -> service.execute(command));
    verifyNoInteractions(deleteProvincePort, getProvinceByIdPort);
  }
}
