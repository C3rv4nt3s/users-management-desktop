package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.domain.exception.ProvinceNotFoundException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class DeleteProvinceHandler implements OperationHandler {

  private final ProvinceController provinceController;
  private final ConsoleIO console;

  @Override
  public void handle() {
    final String id = console.readRequired("Province code to delete: ");
    try {
      provinceController.deleteProvince(id);
      console.println("  Province deleted successfully.");
    } catch (final ProvinceNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
