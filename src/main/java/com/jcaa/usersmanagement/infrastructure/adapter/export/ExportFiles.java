package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import lombok.experimental.UtilityClass;

/** Utilidades compartidas por las estrategias de exportación. */
@UtilityClass
class ExportFiles {

  static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  /** Crea la carpeta de destino si no existe. */
  static void prepareTarget(final Path targetFile) throws IOException {
    final Path parent = targetFile.toAbsolutePath().getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }
  }

  /** Describe los filtros aplicados, por ejemplo "codigo_municipio = 13034". */
  static String describeFilters(final QueryResultModel result) {
    if (result.getFilters().isEmpty()) {
      return "sin filtros";
    }
    return result.getFilters().entrySet().stream()
        .map(entry -> entry.getKey() + " = " + entry.getValue())
        .collect(Collectors.joining(", "));
  }
}
