package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ProvinceResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ListProvincesHandler implements OperationHandler {

  private final ProvinceController provinceController;
  private final ProvinceResponsePrinter printer;

  @Override
  public void handle() {
    printer.printList(provinceController.listAllProvinces());
  }
}
