package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.ProvinceAlreadyExistsException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ProvinceResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.CreateProvinceRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class CreateProvinceHandler implements OperationHandler {

  private final ProvinceController provinceController;
  private final ConsoleIO console;
  private final ProvinceResponsePrinter printer;

  @Override
  public void handle() {
    final String id   = console.readRequired("Code (2 digits, e.g. 13): ");
    final String name = console.readRequired("Name                    : ");

    try {
      final var created = provinceController.createProvince(new CreateProvinceRequest(id, name));
      console.println("\n  Province created successfully.");
      printer.print(created);
    } catch (final ProvinceAlreadyExistsException exception) {
      console.println("  Error: " + exception.getMessage());
    }
  }
}
