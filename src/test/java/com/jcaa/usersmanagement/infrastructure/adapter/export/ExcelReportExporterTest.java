package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.parsers.DocumentBuilderFactory;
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

@DisplayName("ExcelReportExporter")
class ExcelReportExporterTest {

  private static final QueryResultModel RESULT =
      new QueryResultModel(
          CensusQuery.PEOPLE_OF_MUNICIPALITY,
          Map.of("codigo_municipio", "13034"),
          List.of("id_persona", "nombres", "apellidos", "total"),
          List.of(
              List.of("P001", "Ana", "García Ruiz", "7"),
              List.of("P003", "Lucía", "Martín & Soto <test>", "12")),
          LocalDateTime.of(2026, 11, 15, 10, 30));

  private final ExcelReportExporter exporter = new ExcelReportExporter();

  private static Map<String, String> unzip(final Path file) throws Exception {
    final Map<String, String> entries = new HashMap<>();
    try (InputStream input = Files.newInputStream(file);
        ZipInputStream zip = new ZipInputStream(input)) {
      ZipEntry entry;
      while ((entry = zip.getNextEntry()) != null) {
        entries.put(entry.getName(), new String(zip.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
      }
    }
    return entries;
  }

  @Test
  @DisplayName("format() es EXCEL")
  void shouldDeclareExcelFormat() {
    assertEquals(ExportFormat.EXCEL, exporter.format());
  }

  @Test
  @DisplayName("export() genera un .xlsx (ZIP) con todas las partes y XML bien formado")
  void shouldWriteWellFormedWorkbook(@TempDir final Path dir) throws Exception {
    final Path file = exporter.export(RESULT, dir.resolve("consulta-13.xlsx"));

    final Map<String, String> entries = unzip(file);
    assertTrue(entries.keySet().containsAll(List.of(
        "[Content_Types].xml", "_rels/.rels", "xl/workbook.xml", "xl/_rels/workbook.xml.rels",
        "xl/styles.xml", "xl/worksheets/sheet1.xml")));
    for (final Map.Entry<String, String> entry : entries.entrySet()) {
      assertDoesNotThrow(
          () -> DocumentBuilderFactory.newInstance().newDocumentBuilder()
              .parse(new ByteArrayInputStream(entry.getValue().getBytes(java.nio.charset.StandardCharsets.UTF_8))),
          "XML mal formado en " + entry.getKey());
    }
  }

  @Test
  @DisplayName("La hoja contiene título, encabezados, datos escapados y números como celdas numéricas")
  void shouldWriteSheetContent(@TempDir final Path dir) throws Exception {
    final String sheet = unzip(exporter.export(RESULT, dir.resolve("r.xlsx"))).get("xl/worksheets/sheet1.xml");

    assertAll(
        () -> assertTrue(sheet.contains("Consulta #13")),
        () -> assertTrue(sheet.contains(">id_persona<")),
        () -> assertTrue(sheet.contains(">Lucía<")),
        () -> assertTrue(sheet.contains("Martín &amp; Soto &lt;test&gt;")),
        () -> assertTrue(sheet.contains("<v>12</v>"), "la columna total debe ser numérica"),
        () -> assertTrue(sheet.contains(">P001<"), "los identificadores quedan como texto"));
  }

  @Test
  @DisplayName("columnLetters() convierte índices a letras de columna de Excel")
  void shouldConvertColumnIndexToLetters() {
    assertAll(
        () -> assertEquals("A", XlsxWorkbookWriter.columnLetters(0)),
        () -> assertEquals("Z", XlsxWorkbookWriter.columnLetters(25)),
        () -> assertEquals("AA", XlsxWorkbookWriter.columnLetters(26)));
  }

  @Test
  @DisplayName("export() lanza ReportExportException si no puede escribir el archivo")
  void shouldFailWhenTargetIsADirectory(@TempDir final Path dir) {
    assertThrows(ReportExportException.class, () -> exporter.export(RESULT, dir));
  }
}
