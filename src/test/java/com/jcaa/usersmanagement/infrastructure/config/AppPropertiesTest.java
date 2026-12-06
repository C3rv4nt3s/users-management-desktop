package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for AppProperties.
 *
 * <p>Covers: constructor happy path, {@code doLoad()} exceptional branches (null stream and failing
 * stream), {@code get()} (existing key and missing key), and {@code getInt()} (valid numeric value
 * and non-numeric value).
 */
@DisplayName("AppProperties")
class AppPropertiesTest {

  private static final String KEY_STRING = "db.host";
  private static final String KEY_INT = "db.port";
  private static final String KEY_MISSING = "nonexistent.key";

  private static final String EXPECTED_STRING = "localhost";
  private static final int EXPECTED_INT = 3306;

  private AppProperties appProperties;

  @BeforeEach
  void setUp() {
    appProperties = new AppProperties();
  }

  // ── constructor — happy path

  @Test
  @DisplayName("constructor loads application.properties without throwing")
  void shouldLoadPropertiesFileWithoutThrowing() {
    // Assert (Arrange + Act done in @BeforeEach)
    assertNotNull(
        appProperties, "constructor must not throw when the file exists in the classpath");
  }

  // ── doLoad() — null stream (file not found)

  @Test
  @DisplayName("constructor(InputStream) loads properties from a valid stream")
  void shouldLoadPropertiesFromValidStream() throws IOException {
    // Arrange
    final String content = "custom.key=custom.value\n";

    // Act + Assert
    try (final InputStream stream =
        new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
      final AppProperties loaded = new AppProperties(stream);
      assertEquals(
          "custom.value",
          loaded.get("custom.key"),
          "must load the property value from the injected stream");
    }
  }

  @Test
  @DisplayName(
      "constructor(InputStream) throws NullPointerException when stream is null (file not found)")
  void shouldThrowNullPointerExceptionWhenStreamIsNull() {
    // Arrange
    // Act + Assert
    assertThrows(
        NullPointerException.class,
        () -> new AppProperties(null),
        "must throw NullPointerException when the InputStream is null");
  }

  // ── doLoad() — IOException on read

  @Test
  @DisplayName("constructor throws ConfigurationException when the stream fails on read")
  void shouldThrowConfigurationExceptionOnIOException() throws IOException {
    // Arrange — InputStream that throws IOException on every read attempt
    try (final InputStream failingStream =
        new InputStream() {
          @Override
          public int read() throws IOException {
            throw new IOException("Simulated read failure");
          }

          @Override
          public int read(final byte[] buffer, final int offset, final int length)
              throws IOException {
            throw new IOException("Simulated read failure");
          }
        }) {

      // Act + Assert
      assertThrows(
          ConfigurationException.class,
          () -> new AppProperties(failingStream),
          "must throw ConfigurationException when the InputStream throws IOException on read");
    }
  }

  // ── get()

  @Test
  @DisplayName("get() returns the correct value for an existing key")
  void shouldReturnCorrectValueForExistingKey() {
    // Act
    final String result = appProperties.get(KEY_STRING);

    // Assert
    assertEquals(
        EXPECTED_STRING,
        result,
        "value must match the one defined in the test application.properties");
  }

  @Test
  @DisplayName("get() throws NullPointerException when the key does not exist")
  void shouldThrowNullPointerExceptionForMissingKey() {
    // Act + Assert
    final NullPointerException exception =
        assertThrows(NullPointerException.class, () -> appProperties.get(KEY_MISSING));

    assertTrue(
        exception.getMessage().contains(KEY_MISSING),
        "error message must include the searched key to ease diagnosis");
  }

  // ── getInt()

  @Test
  @DisplayName("getInt() returns the correct integer for a numeric key")
  void shouldReturnParsedIntForNumericKey() {
    // Act
    final int result = appProperties.getInt(KEY_INT);

    // Assert
    assertEquals(
        EXPECTED_INT,
        result,
        "integer value must match the one defined in the test application.properties");
  }

  @Test
  @DisplayName("getInt() throws NumberFormatException when the value is not a valid integer")
  void shouldThrowNumberFormatExceptionForNonIntegerValue() {
    // Act + Assert
    assertThrows(
        NumberFormatException.class,
        () -> appProperties.getInt(KEY_STRING),
        "must throw NumberFormatException when the key value is a non-numeric string");
  }

  // ── overrides externos (credenciales fuera del repositorio) ───────────────────────────

  private static java.io.InputStream classpathStream(final String content) {
    return new java.io.ByteArrayInputStream(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
  }

  @Test
  @DisplayName("Una variable de entorno tiene prioridad sobre el archivo del classpath")
  void shouldPreferEnvironmentVariableOverClasspath() {
    final AppProperties props =
        new AppProperties(
            classpathStream("db.host=localhost\n"),
            name -> "DB_HOST".equals(name) ? "remote.example.com" : null,
            null);

    assertEquals("remote.example.com", props.get("db.host"));
  }

  @Test
  @DisplayName("El archivo externo tiene prioridad sobre el classpath y la variable de entorno sobre ambos")
  void shouldApplyExternalFileBelowEnvironment(@org.junit.jupiter.api.io.TempDir final java.nio.file.Path dir)
      throws java.io.IOException {
    final java.nio.file.Path external = dir.resolve("application.properties");
    java.nio.file.Files.writeString(external, "db.host=external-host\ndb.name=censo\n");

    final AppProperties props =
        new AppProperties(
            classpathStream("db.host=localhost\ndb.name=crud\ndb.port=3306\n"),
            name -> "DB_NAME".equals(name) ? "from-env" : null,
            external);

    assertAll(
        () -> assertEquals("external-host", props.get("db.host")),
        () -> assertEquals("from-env", props.get("db.name")),
        () -> assertEquals(3306, props.getInt("db.port")));
  }

  @Test
  @DisplayName("Si el archivo externo indicado no existe se lanza ConfigurationException")
  void shouldFailWhenExternalFileDoesNotExist(@org.junit.jupiter.api.io.TempDir final java.nio.file.Path dir) {
    final java.nio.file.Path missing = dir.resolve("no-existe.properties");
    final java.io.InputStream stream = classpathStream("db.host=localhost\n");

    assertThrows(ConfigurationException.class, () -> new AppProperties(stream, name -> null, missing));
  }

  @Test
  @DisplayName("getOrDefault() devuelve el valor por defecto cuando la clave no está configurada")
  void shouldReturnDefaultForMissingOptionalKey() {
    final AppProperties props = new AppProperties(classpathStream("db.host=localhost\n"), n -> null, null);

    assertAll(
        () -> assertEquals("reports", props.getOrDefault("reports.output.dir", "reports")),
        () -> assertEquals("localhost", props.getOrDefault("db.host", "otro")));
  }

  @Test
  @DisplayName("toEnvironmentName() convierte la clave al nombre de variable de entorno")
  void shouldConvertKeyToEnvironmentName() {
    assertAll(
        () -> assertEquals("DB_PASSWORD", AppProperties.toEnvironmentName("db.password")),
        () -> assertEquals("SMTP_FROM_ADDRESS", AppProperties.toEnvironmentName("smtp.from.address")),
        () -> assertEquals("REPORTS_NOTIFY_TO", AppProperties.toEnvironmentName("reports.notify-to")));
  }
}
