package com.jcaa.usersmanagement.domain.model;

import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import java.nio.file.Path;
import java.time.LocalDateTime;
import lombok.Value;

/** Datos de un reporte ya generado: lo que se muestra al usuario y lo que se notifica por correo. */
@Value
public class ExportedReportModel {

  CensusQuery query;
  ExportFormat format;
  int recordCount;
  Path file;
  LocalDateTime generatedAt;

  public String fileName() {
    return file.getFileName().toString();
  }
}
