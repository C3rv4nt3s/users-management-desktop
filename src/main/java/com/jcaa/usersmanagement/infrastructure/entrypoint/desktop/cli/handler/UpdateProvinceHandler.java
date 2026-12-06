package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ProvinceResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.UpdateProvinceRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UpdateProvinceHandler implements OperationHandler {

  private final ProvinceController provinceController;
  private final ConsoleIO console;
  private final ProvinceResponsePrinter printer;

  @Override
  public void handle() {
    final String id   = console.readRequired("Province code : ");
    final String name = console.readRequired("New name      : ");

    try {
      final var updated = provinceController.updateProvince(new UpdateProvinceRequest(id, name));
      console.println("\n  Province updated successfully.");
      printer.print(updated);
    } catch (final ProvinceNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
