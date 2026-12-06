package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

@DisplayName("JsonReportExporter")
class JsonReportExporterTest {

  private static final QueryResultModel RESULT =
      new QueryResultModel(
          CensusQuery.PEOPLE_OF_MUNICIPALITY,
          Map.of("codigo_municipio", "13034"),
          List.of("id_persona", "nombres", "apellidos", "total"),
          List.of(
              List.of("P001", "Ana", "García Ruiz", "7"),
              List.of("P003", "Lucía", "Martín & Soto <test>", "12")),
          LocalDateTime.of(2026, 11, 15, 10, 30));

  private final JsonReportExporter exporter = new JsonReportExporter();

  @Test
  @DisplayName("format() es JSON")
  void shouldDeclareJsonFormat() {
    assertEquals(ExportFormat.JSON, exporter.format());
  }

  @Test
  @DisplayName("export() escribe un JSON válido con la consulta, los filtros y los registros")
  void shouldWriteValidJson(@TempDir final Path dir) throws Exception {
    final Path file = exporter.export(RESULT, dir.resolve("sub/consulta-13.json"));

    final JsonNode json = new ObjectMapper().readTree(Files.readString(file));
    assertAll(
        () -> assertEquals(13, json.get("consulta").get("numero").asInt()),
        () -> assertEquals("13034", json.get("consulta").get("filtros").get("codigo_municipio").asText()),
        () -> assertEquals(2, json.get("totalRegistros").asInt()),
        () -> assertEquals("2026-11-15 10:30:00", json.get("ejecutadaEn").asText()),
        () -> assertEquals("Lucía", json.get("registros").get(1).get("nombres").asText()),
        () -> assertEquals("Martín & Soto <test>", json.get("registros").get(1).get("apellidos").asText()));
  }

  @Test
  @DisplayName("export() lanza ReportExportException si no puede escribir el archivo")
  void shouldFailWhenTargetIsADirectory(@TempDir final Path dir) {
    assertThrows(ReportExportException.class, () -> exporter.export(RESULT, dir));
  }
}
