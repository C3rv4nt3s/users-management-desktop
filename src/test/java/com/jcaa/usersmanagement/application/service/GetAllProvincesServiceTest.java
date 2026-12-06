package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.out.GetAllProvincesPort;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("GetAllProvincesService")
@ExtendWith(MockitoExtension.class)
class GetAllProvincesServiceTest {

  @Mock private GetAllProvincesPort getAllProvincesPort;

  private GetAllProvincesService service;

  @BeforeEach
  void setUp() {
    service = new GetAllProvincesService(getAllProvincesPort);
  }

  @Test
  @DisplayName("execute() retorna la lista de provincias del puerto")
  void shouldReturnProvincesFromPort() {
    final ProvinceModel province =
        ProvinceModel.create(new ProvinceId("13"), new ProvinceName("Ciudad Real"));
    when(getAllProvincesPort.getAll()).thenReturn(List.of(province));

    final List<ProvinceModel> result = service.execute();

    assertAll(
        () -> assertEquals(1, result.size()),
        () -> assertSame(province, result.get(0)));
  }

  @Test
  @DisplayName("execute() retorna lista vacía cuando no hay provincias")
  void shouldReturnEmptyListWhenNoProvinces() {
    when(getAllProvincesPort.getAll()).thenReturn(List.of());

    assertTrue(service.execute().isEmpty());
  }
}
