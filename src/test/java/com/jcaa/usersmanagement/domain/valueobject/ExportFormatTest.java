package com.jcaa.usersmanagement.domain.valueobject;

import static org.junit.jupiter.api.Assertions.*;

import com.jcaa.usersmanagement.domain.exception.UnsupportedExportFormatException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("ExportFormat")
class ExportFormatTest {

  @Test
  @DisplayName("from() reconoce json, excel/xlsx y pdf sin importar mayúsculas ni espacios")
  void shouldRecognizeEveryAlias() {
    assertAll(
        () -> assertEquals(ExportFormat.JSON, ExportFormat.from(" JSON ")),
        () -> assertEquals(ExportFormat.EXCEL, ExportFormat.from("excel")),
        () -> assertEquals(ExportFormat.EXCEL, ExportFormat.from("XLSX")),
        () -> assertEquals(ExportFormat.PDF, ExportFormat.from("Pdf")));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "csv", "word"})
  @NullSource
  @DisplayName("from() lanza UnsupportedExportFormatException para formatos desconocidos")
  void shouldRejectUnknownFormats(final String value) {
    assertThrows(UnsupportedExportFormatException.class, () -> ExportFormat.from(value));
  }

  @Test
  @DisplayName("Cada formato tiene la extensión de archivo correcta")
  void shouldExposeFileExtension() {
    assertAll(
        () -> assertEquals("json", ExportFormat.JSON.extension()),
        () -> assertEquals("xlsx", ExportFormat.EXCEL.extension()),
        () -> assertEquals("pdf", ExportFormat.PDF.extension()));
  }
}
