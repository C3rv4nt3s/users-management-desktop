package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jcaa.usersmanagement.domain.exception.ProvinceAlreadyExistsException;
import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ProvinceResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ProvinceResponse;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests for the province CLI handlers: the controller is mocked and the console is in memory. */
@DisplayName("Province CLI handlers")
@ExtendWith(MockitoExtension.class)
class ProvinceHandlersTest {

  private static final ProvinceResponse CIUDAD_REAL = new ProvinceResponse("13", "Ciudad Real");

  @Mock private ProvinceController provinceController;

  private ByteArrayOutputStream output;

  @BeforeEach
  void setUp() {
    output = new ByteArrayOutputStream();
  }

  private ConsoleIO consoleWithInput(final String input) {
    return new ConsoleIO(new Scanner(input), new PrintStream(output, true, StandardCharsets.UTF_8));
  }

  private String screen() {
    return output.toString(StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("ListProvincesHandler prints every province returned by the controller")
  void listHandler_printsProvinces() {
    final ConsoleIO console = consoleWithInput("");
    when(provinceController.listAllProvinces()).thenReturn(List.of(CIUDAD_REAL));

    new ListProvincesHandler(provinceController, new ProvinceResponsePrinter(console)).handle();

    assertAll(
        () -> assertTrue(screen().contains("Total: 1 province(s)")),
        () -> assertTrue(screen().contains("Ciudad Real")));
  }

  @Test
  @DisplayName("ListProvincesHandler tells the user when there are no provinces")
  void listHandler_printsMessageWhenEmpty() {
    final ConsoleIO console = consoleWithInput("");
    when(provinceController.listAllProvinces()).thenReturn(List.of());

    new ListProvincesHandler(provinceController, new ProvinceResponsePrinter(console)).handle();

    assertTrue(screen().contains("No provinces found."));
  }

  @Test
  @DisplayName("FindProvinceByIdHandler prints the province found")
  void findHandler_printsProvince() {
    final ConsoleIO console = consoleWithInput("13\n");
    when(provinceController.findProvinceById("13")).thenReturn(CIUDAD_REAL);

    new FindProvinceByIdHandler(provinceController, console, new ProvinceResponsePrinter(console))
        .handle();

    assertTrue(screen().contains("Ciudad Real"));
  }

  @Test
  @DisplayName("FindProvinceByIdHandler reports 'Not found' when the code does not exist")
  void findHandler_reportsNotFound() {
    final ConsoleIO console = consoleWithInput("99\n");
    when(provinceController.findProvinceById("99"))
        .thenThrow(ProvinceNotFoundException.becauseIdWasNotFound("99"));

    new FindProvinceByIdHandler(provinceController, console, new ProvinceResponsePrinter(console))
        .handle();

    assertTrue(screen().contains("Not found:"));
  }

  @Test
  @DisplayName("CreateProvinceHandler creates the province and shows it")
  void createHandler_createsProvince() {
    final ConsoleIO console = consoleWithInput("13\nCiudad Real\n");
    when(provinceController.createProvince(any())).thenReturn(CIUDAD_REAL);

    new CreateProvinceHandler(provinceController, console, new ProvinceResponsePrinter(console))
        .handle();

    assertAll(
        () -> assertTrue(screen().contains("Province created successfully.")),
        () -> assertTrue(screen().contains("Ciudad Real")));
  }

  @Test
  @DisplayName("CreateProvinceHandler reports the error when the code already exists")
  void createHandler_reportsAlreadyExists() {
    final ConsoleIO console = consoleWithInput("13\nCiudad Real\n");
    when(provinceController.createProvince(any()))
        .thenThrow(ProvinceAlreadyExistsException.becauseIdAlreadyExists("13"));

    new CreateProvinceHandler(provinceController, console, new ProvinceResponsePrinter(console))
        .handle();

    assertTrue(screen().contains("Error:"));
  }

  @Test
  @DisplayName("UpdateProvinceHandler updates the province and shows the result")
  void updateHandler_updatesProvince() {
    final ConsoleIO console = consoleWithInput("13\nCiudad Real Norte\n");
    when(provinceController.updateProvince(any()))
        .thenReturn(new ProvinceResponse("13", "Ciudad Real Norte"));

    new UpdateProvinceHandler(provinceController, console, new ProvinceResponsePrinter(console))
        .handle();

    assertAll(
        () -> assertTrue(screen().contains("Province updated successfully.")),
        () -> assertTrue(screen().contains("Ciudad Real Norte")));
  }

  @Test
  @DisplayName("DeleteProvinceHandler deletes the province")
  void deleteHandler_deletesProvince() {
    final ConsoleIO console = consoleWithInput("13\n");

    new DeleteProvinceHandler(provinceController, console).handle();

    verify(provinceController).deleteProvince("13");
    assertTrue(screen().contains("Province deleted successfully."));
  }
}
