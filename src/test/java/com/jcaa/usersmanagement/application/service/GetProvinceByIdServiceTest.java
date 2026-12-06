package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.GetProvinceByIdPort;
import com.jcaa.usersmanagement.application.service.dto.query.GetProvinceByIdQuery;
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

@DisplayName("GetProvinceByIdService")
@ExtendWith(MockitoExtension.class)
class GetProvinceByIdServiceTest {

  @Mock private GetProvinceByIdPort getProvinceByIdPort;

  private GetProvinceByIdService service;

  @BeforeEach
  void setUp() {
    try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      service = new GetProvinceByIdService(getProvinceByIdPort, validatorFactory.getValidator());
    }
  }

  @Test
  @DisplayName("execute() retorna la provincia cuando existe")
  void shouldReturnProvinceWhenExists() {
    final ProvinceModel existing =
        ProvinceModel.create(new ProvinceId("13"), new ProvinceName("Ciudad Real"));
    when(getProvinceByIdPort.getById(any())).thenReturn(Optional.of(existing));

    final ProvinceModel result = service.execute(new GetProvinceByIdQuery("13"));

    assertSame(existing, result);
    verify(getProvinceByIdPort).getById(new ProvinceId("13"));
  }

  @Test
  @DisplayName("execute() lanza ProvinceNotFoundException cuando el id no existe")
  void shouldThrowWhenProvinceNotFound() {
    when(getProvinceByIdPort.getById(any())).thenReturn(Optional.empty());

    assertThrows(
        ProvinceNotFoundException.class, () -> service.execute(new GetProvinceByIdQuery("99")));
  }

  @Test
  @DisplayName("execute() lanza ConstraintViolationException cuando el id está en blanco")
  void shouldThrowWhenQueryIsInvalid() {
    assertThrows(
        ConstraintViolationException.class, () -> service.execute(new GetProvinceByIdQuery("  ")));
    verifyNoInteractions(getProvinceByIdPort);
  }
}
