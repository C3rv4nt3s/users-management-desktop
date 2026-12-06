package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CensusReportsHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateMunicipalityHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateProvinceHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteMunicipalityHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteProvinceHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindMunicipalityByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindProvinceByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListMunicipalitiesHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListProvincesHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateMunicipalityHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateProvinceHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.MunicipalityResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ProvinceResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.QueryResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.MunicipalityController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

  private static final String BANNER =
      """
      ==========================================
           Users Management System
      ==========================================""";

  private static final String MENU_BORDER = "  ==========================================";

  private final UserController userController;
  private final MunicipalityController municipalityController;
  private final ProvinceController provinceController;
  private final ReportController reportController;
  private final ConsoleIO console;

  public void start() {
    console.println(BANNER);
    final UserResponsePrinter printer = new UserResponsePrinter(console);
    final MunicipalityResponsePrinter municipalityPrinter = new MunicipalityResponsePrinter(console);
    final ProvinceResponsePrinter provincePrinter = new ProvinceResponsePrinter(console);
    runLoop(buildHandlers(printer, municipalityPrinter, provincePrinter));
  }

  private void runLoop(final Map<MenuOption, OperationHandler> handlers) {
    boolean running = true;
    while (running) {
      printMenu();
      final int choice = console.readInt("\n  Option: ");
      final Optional<MenuOption> option = MenuOption.fromNumber(choice);

      if (option.isEmpty()) {
        console.println("  Invalid option. Please try again.");
      } else if (option.get() == MenuOption.EXIT) {
        console.println("\n  Goodbye!\n");
        running = false;
      } else {
        executeHandler(handlers, option.get());
      }
    }
  }

  private void executeHandler(
      final Map<MenuOption, OperationHandler> handlers, final MenuOption option) {
    try {
      handlers.get(option).handle();
    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");
      exception.getConstraintViolations()
          .forEach(violation -> console.println("    - " + violation.getMessage()));
    } catch (final RuntimeException exception) {
      console.println("  Unexpected error: " + exception.getMessage());
    }
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
      final UserResponsePrinter printer,
      final MunicipalityResponsePrinter municipalityPrinter,
      final ProvinceResponsePrinter provincePrinter) {
    return Map.ofEntries(
        Map.entry(MenuOption.LIST_USERS, new ListUsersHandler(userController, printer)),
        Map.entry(MenuOption.FIND_USER, new FindUserByIdHandler(userController, console, printer)),
        Map.entry(MenuOption.CREATE_USER, new CreateUserHandler(userController, console, printer)),
        Map.entry(MenuOption.UPDATE_USER, new UpdateUserHandler(userController, console, printer)),
        Map.entry(MenuOption.DELETE_USER, new DeleteUserHandler(userController, console)),
        Map.entry(MenuOption.LOGIN, new LoginHandler(userController, console, printer)),
        Map.entry(
            MenuOption.LIST_MUNICIPALITIES,
            new ListMunicipalitiesHandler(municipalityController, municipalityPrinter)),
        Map.entry(
            MenuOption.FIND_MUNICIPALITY,
            new FindMunicipalityByIdHandler(municipalityController, console, municipalityPrinter)),
        Map.entry(
            MenuOption.CREATE_MUNICIPALITY,
            new CreateMunicipalityHandler(municipalityController, console, municipalityPrinter)),
        Map.entry(
            MenuOption.UPDATE_MUNICIPALITY,
            new UpdateMunicipalityHandler(municipalityController, console, municipalityPrinter)),
        Map.entry(
            MenuOption.DELETE_MUNICIPALITY,
            new DeleteMunicipalityHandler(municipalityController, console)),
        Map.entry(
            MenuOption.LIST_PROVINCES,
            new ListProvincesHandler(provinceController, provincePrinter)),
        Map.entry(
            MenuOption.FIND_PROVINCE,
            new FindProvinceByIdHandler(provinceController, console, provincePrinter)),
        Map.entry(
            MenuOption.CREATE_PROVINCE,
            new CreateProvinceHandler(provinceController, console, provincePrinter)),
        Map.entry(
            MenuOption.UPDATE_PROVINCE,
            new UpdateProvinceHandler(provinceController, console, provincePrinter)),
        Map.entry(
            MenuOption.DELETE_PROVINCE,
            new DeleteProvinceHandler(provinceController, console)),
        Map.entry(
            MenuOption.CENSUS_REPORTS,
            new CensusReportsHandler(reportController, console, new QueryResultPrinter(console))));
  }

  private void printMenu() {
    console.println();
    console.println(MENU_BORDER);
    console.println("    Main Menu");
    console.println(MENU_BORDER);
    for (final MenuOption option : MenuOption.values()) {
      console.printf("    [%d] %s%n", option.getNumber(), option.getDescription());
    }
    console.println(MENU_BORDER);
  }
}