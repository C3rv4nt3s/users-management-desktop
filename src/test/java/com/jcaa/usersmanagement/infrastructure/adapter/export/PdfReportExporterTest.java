package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.lowagie.text.pdf.PdfReader;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.CensusQuery;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;
import com.jcaa.usersmanagement.domain.valueobject.ExportFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("PdfReportExporter")
class PdfReportExporterTest {

  private static final QueryResultModel RESULT =
      new QueryResultModel(
          CensusQuery.PEOPLE_OF_MUNICIPALITY,
          Map.of("codigo_municipio", "13034"),
          List.of("id_persona", "nombres", "apellidos", "total"),
          List.of(
              List.of("P001", "Ana", "García Ruiz", "7"),
              List.of("P003", "Lucía", "Martín & Soto <test>", "12")),
          LocalDateTime.of(2026, 11, 15, 10, 30));

  private final PdfReportExporter exporter = new PdfReportExporter();

  @Test
  @DisplayName("format() es PDF")
  void shouldDeclarePdfFormat() {
    assertEquals(ExportFormat.PDF, exporter.format());
  }

  @Test
  @DisplayName("export() genera un PDF válido con al menos una página")
  void shouldWriteValidPdf(@TempDir final Path dir) throws Exception {
    final Path file = exporter.export(RESULT, dir.resolve("sub/consulta-13.pdf"));

    final byte[] bytes = Files.readAllBytes(file);
    assertTrue(new String(bytes, 0, 5, java.nio.charset.StandardCharsets.ISO_8859_1).startsWith("%PDF-"));
    final PdfReader reader = new PdfReader(file.toString());
    try {
      assertTrue(reader.getNumberOfPages() >= 1);
    } finally {
      reader.close();
    }
  }

  @Test
  @DisplayName("export() también funciona cuando la consulta no devuelve registros")
  void shouldWritePdfWithoutRows(@TempDir final Path dir) {
    final QueryResultModel empty =
        new QueryResultModel(
            CensusQuery.PEOPLE_IN_FOREIGN_COUNTRY, Map.of("pais", "Japón"), List.of("id_persona"),
            List.of(), LocalDateTime.of(2026, 11, 15, 10, 30));

    assertTrue(Files.exists(exporter.export(empty, dir.resolve("vacio.pdf"))));
  }

  @Test
  @DisplayName("export() lanza ReportExportException si no puede escribir el archivo")
  void shouldFailWhenTargetIsADirectory(@TempDir final Path dir) {
    assertThrows(ReportExportException.class, () -> exporter.export(RESULT, dir));
  }
}
