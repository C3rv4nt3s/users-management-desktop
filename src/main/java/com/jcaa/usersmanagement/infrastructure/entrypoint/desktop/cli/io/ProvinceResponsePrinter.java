package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.ProvinceResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ProvinceResponsePrinter {

  private static final String SEPARATOR = "-".repeat(52);
  private static final String ROW_FORMAT = "  %-14s : %s%n";

  private final ConsoleIO console;

  public void print(final ProvinceResponse response) {
    console.println(SEPARATOR);
    console.printf(ROW_FORMAT, "Code", response.id());
    console.printf(ROW_FORMAT, "Name", response.name());
    console.println(SEPARATOR);
  }

  public void printList(final List<ProvinceResponse> provinces) {
    if (provinces.isEmpty()) {
      console.println("  No provinces found.");
      return;
    }
    console.printf("%n  Total: %d province(s)%n", provinces.size());
    provinces.forEach(this::print);
  }
}
