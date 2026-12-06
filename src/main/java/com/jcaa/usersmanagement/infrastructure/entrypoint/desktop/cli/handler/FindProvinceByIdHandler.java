package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ProvinceResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class FindProvinceByIdHandler implements OperationHandler {

  private final ProvinceController provinceController;
  private final ConsoleIO console;
  private final ProvinceResponsePrinter printer;

  @Override
  public void handle() {
    final String id = console.readRequired("Province code: ");
    try {
      printer.print(provinceController.findProvinceById(id));
    } catch (final ProvinceNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
