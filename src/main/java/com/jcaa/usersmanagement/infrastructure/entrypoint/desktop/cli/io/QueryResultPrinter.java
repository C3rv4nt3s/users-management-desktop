package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.dto.QueryResultResponse;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

/** Imprime el resultado de una consulta como una tabla de texto en la consola. */
@RequiredArgsConstructor
public final class QueryResultPrinter {

  private static final int MAX_COLUMN_WIDTH = 28;

  private final ConsoleIO console;

  public void print(final QueryResultResponse result) {
    console.println();
    console.println("  " + result.title());
    if (!result.filters().isEmpty()) {
      console.println(
          "  Filters: "
              + result.filters().entrySet().stream()
                  .map(entry -> entry.getKey() + " = " + entry.getValue())
                  .collect(Collectors.joining(", ")));
    }
    if (result.rows().isEmpty()) {
      console.println("  No records match the given filters.");
    } else {
      printTable(result.columns(), result.rows());
    }
    console.printf(
        "  %d record(s) | executed at %s%n", result.recordCount(), result.executedAt().replace('T', ' '));
  }

  private void printTable(final List<String> columns, final List<List<String>> rows) {
    final int[] widths = new int[columns.size()];
    for (int index = 0; index < columns.size(); index++) {
      int width = columns.get(index).length();
      for (final List<String> row : rows) {
        width = Math.max(width, row.get(index).length());
      }
      widths[index] = Math.min(width, MAX_COLUMN_WIDTH);
    }
    final String separator = separator(widths);
    console.println(separator);
    console.println(line(columns, widths));
    console.println(separator);
    rows.forEach(row -> console.println(line(row, widths)));
    console.println(separator);
  }

  private static String separator(final int[] widths) {
    final StringBuilder builder = new StringBuilder("  +");
    for (final int width : widths) {
      builder.append("-".repeat(width + 2)).append('+');
    }
    return builder.toString();
  }

  private static String line(final List<String> values, final int[] widths) {
    final StringBuilder builder = new StringBuilder("  |");
    for (int index = 0; index < widths.length; index++) {
      builder.append(' ').append(pad(values.get(index), widths[index])).append(" |");
    }
    return builder.toString();
  }

  private static String pad(final String value, final int width) {
    final String text = value.length() > width ? value.substring(0, width - 3) + "..." : value;
    return text + " ".repeat(width - text.length());
  }
}
