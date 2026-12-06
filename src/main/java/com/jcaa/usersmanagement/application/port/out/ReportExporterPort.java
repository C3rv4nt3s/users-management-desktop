package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import java.nio.file.Path;

/**
 * Contrato común del patrón Strategy para exportar resultados. Hay una estrategia por formato
 * (JSON, Excel, PDF); el servicio elige cuál usar según el formato pedido por el usuario.
 */
public interface ReportExporterPort {

  /** Formato que produce esta estrategia. */
  ExportFormat format();

  /** Escribe el resultado en {@code targetFile} y devuelve la ruta del archivo generado. */
  Path export(QueryResultModel result, Path targetFile);
}
