package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.jcaa.usersmanagement.application.port.in.CreateProvinceUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteProvinceUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllProvincesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetProvinceByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateProvinceUseCase;
import com.jcaa.usersmanagement.application.service.dto.command.CreateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateProvinceCommand;
import com.jcaa.usersmanagement.application.service.dto.query.GetProvinceByIdQuery;
import com.jcaa.usersmanagement.domain.exception.ProvinceAlreadyExistsException;
import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.domain.model.ProvinceModel;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceId;
import com.jcaa.usersmanagement.domain.valueobject.ProvinceName;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CreateProvinceRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ProvinceResponse;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.UpdateProvinceRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests for ProvinceController: delegation to every use-case port and DTO mapping. */
@DisplayName("ProvinceController")
@ExtendWith(MockitoExtension.class)
class ProvinceControllerTest {

  @Mock private CreateProvinceUseCase createProvinceUseCase;
  @Mock private UpdateProvinceUseCase updateProvinceUseCase;
  @Mock private DeleteProvinceUseCase deleteProvinceUseCase;
  @Mock private GetProvinceByIdUseCase getProvinceByIdUseCase;
  @Mock private GetAllProvincesUseCase getAllProvincesUseCase;

  private ProvinceController controller;

  private static ProvinceModel buildProvince(final String id, final String name) {
    return ProvinceModel.create(new ProvinceId(id), new ProvinceName(name));
  }

  @BeforeEach
  void setUp() {
    controller =
        new ProvinceController(
            createProvinceUseCase,
            updateProvinceUseCase,
            deleteProvinceUseCase,
            getProvinceByIdUseCase,
            getAllProvincesUseCase);
  }

  @Test
  @DisplayName("listAllProvinces() returns a mapped ProvinceResponse list")
  void listAllProvinces_returnsMappedResponseList() {
    when(getAllProvincesUseCase.execute()).thenReturn(List.of(buildProvince("13", "Ciudad Real")));

    final List<ProvinceResponse> result = controller.listAllProvinces();

    assertAll(
        () -> assertEquals(1, result.size()),
        () -> assertEquals("13", result.get(0).id()),
        () -> assertEquals("Ciudad Real", result.get(0).name()));
  }

  @Test
  @DisplayName("listAllProvinces() returns an empty list when there are no provinces")
  void listAllProvinces_returnsEmptyList() {
    when(getAllProvincesUseCase.execute()).thenReturn(List.of());

    assertTrue(controller.listAllProvinces().isEmpty());
  }

  @Test
  @DisplayName("findProvinceById() builds the query and returns the mapped response")
  void findProvinceById_buildsQueryAndReturnsResponse() {
    when(getProvinceByIdUseCase.execute(any())).thenReturn(buildProvince("13", "Ciudad Real"));

    final ProvinceResponse result = controller.findProvinceById("13");

    final ArgumentCaptor<GetProvinceByIdQuery> captor =
        ArgumentCaptor.forClass(GetProvinceByIdQuery.class);
    verify(getProvinceByIdUseCase).execute(captor.capture());
    assertAll(
        () -> assertEquals("13", captor.getValue().id()),
        () -> assertEquals("Ciudad Real", result.name()));
  }

  @Test
  @DisplayName("findProvinceById() propagates ProvinceNotFoundException")
  void findProvinceById_propagatesNotFound() {
    when(getProvinceByIdUseCase.execute(any()))
        .thenThrow(ProvinceNotFoundException.becauseIdWasNotFound("99"));

    assertThrows(ProvinceNotFoundException.class, () -> controller.findProvinceById("99"));
  }

  @Test
  @DisplayName("createProvince() maps the request to a command and returns the response")
  void createProvince_mapsRequestAndReturnsResponse() {
    when(createProvinceUseCase.execute(any())).thenReturn(buildProvince("13", "Ciudad Real"));

    final ProvinceResponse result =
        controller.createProvince(new CreateProvinceRequest("13", "Ciudad Real"));

    final ArgumentCaptor<CreateProvinceCommand> captor =
        ArgumentCaptor.forClass(CreateProvinceCommand.class);
    verify(createProvinceUseCase).execute(captor.capture());
    assertAll(
        () -> assertEquals("13", captor.getValue().id()),
        () -> assertEquals("Ciudad Real", captor.getValue().name()),
        () -> assertEquals("13", result.id()));
  }

  @Test
  @DisplayName("createProvince() propagates ProvinceAlreadyExistsException")
  void createProvince_propagatesAlreadyExists() {
    when(createProvinceUseCase.execute(any()))
        .thenThrow(ProvinceAlreadyExistsException.becauseIdAlreadyExists("13"));
    final CreateProvinceRequest request = new CreateProvinceRequest("13", "Ciudad Real");

    assertThrows(ProvinceAlreadyExistsException.class, () -> controller.createProvince(request));
  }

  @Test
  @DisplayName("updateProvince() maps the request to a command and returns the response")
  void updateProvince_mapsRequestAndReturnsResponse() {
    when(updateProvinceUseCase.execute(any())).thenReturn(buildProvince("13", "Ciudad Real Norte"));

    final ProvinceResponse result =
        controller.updateProvince(new UpdateProvinceRequest("13", "Ciudad Real Norte"));

    final ArgumentCaptor<UpdateProvinceCommand> captor =
        ArgumentCaptor.forClass(UpdateProvinceCommand.class);
    verify(updateProvinceUseCase).execute(captor.capture());
    assertAll(
        () -> assertEquals("Ciudad Real Norte", captor.getValue().name()),
        () -> assertEquals("Ciudad Real Norte", result.name()));
  }

  @Test
  @DisplayName("deleteProvince() builds the command and delegates to the use case")
  void deleteProvince_buildsCommandAndDelegates() {
    controller.deleteProvince("13");

    final ArgumentCaptor<DeleteProvinceCommand> captor =
        ArgumentCaptor.forClass(DeleteProvinceCommand.class);
    verify(deleteProvinceUseCase).execute(captor.capture());
    assertEquals("13", captor.getValue().id());
  }

  @Test
  @DisplayName("deleteProvince() propagates ProvinceNotFoundException")
  void deleteProvince_propagatesNotFound() {
    doThrow(ProvinceNotFoundException.becauseIdWasNotFound("99"))
        .when(deleteProvinceUseCase)
        .execute(any());

    assertThrows(ProvinceNotFoundException.class, () -> controller.deleteProvince("99"));
  }
}
