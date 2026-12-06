package com.jcaa.usersmanagement.infrastructure.config;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.function.UnaryOperator;

/**
 * Configuración de la aplicación.
 *
 * <p>{@link #withExternalOverrides()} permite mantener las credenciales FUERA del repositorio. Cada
 * clave se busca en este orden:
 *
 * <ol>
 *   <li>Variable de entorno (la clave en mayúsculas y con "_": {@code db.password} → {@code
 *       DB_PASSWORD}).
 *   <li>Archivo externo: el indicado en la variable {@code USERS_MANAGEMENT_CONFIG} o, por defecto,
 *       {@code ~/.users-management/application.properties}.
 *   <li>{@code application.properties} del classpath (solo valores de ejemplo, sin secretos).
 * </ol>
 */
public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";
  static final String EXTERNAL_FILE_VARIABLE = "USERS_MANAGEMENT_CONFIG";
  private static final Path DEFAULT_EXTERNAL_FILE =
      Path.of(System.getProperty("user.home"), ".users-management", PROPERTIES_FILE);

  private final Properties properties;
  private final Properties externalProperties;
  private final UnaryOperator<String> environment;

  public AppProperties() {
    this(openClasspathFile());
  }

  // Package-private — test entry point: inject null to simulate file-not-found,
  // a failing stream to simulate IOException, or a valid stream for the happy path.
  AppProperties(final InputStream stream) {
    this(stream, variable -> null, null);
  }

  // Package-private — test entry point for the external overrides.
  AppProperties(
      final InputStream stream, final UnaryOperator<String> environment, final Path externalFile) {
    this.properties = doLoad(stream);
    this.environment = Objects.requireNonNull(environment, "environment");
    this.externalProperties = loadExternalFile(externalFile);
  }

  /** Configuración con variables de entorno y archivo externo por encima del classpath. */
  public static AppProperties withExternalOverrides() {
    final UnaryOperator<String> environment = System::getenv;
    return new AppProperties(openClasspathFile(), environment, resolveExternalFile(environment));
  }

  private static InputStream openClasspathFile() {
    return AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE);
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(stream, "File not found in classpath: " + PROPERTIES_FILE);
    final Properties props = new Properties();
    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  private static Path resolveExternalFile(final UnaryOperator<String> environment) {
    final String customFile = environment.apply(EXTERNAL_FILE_VARIABLE);
    if (customFile == null || customFile.isBlank()) {
      return Files.isRegularFile(DEFAULT_EXTERNAL_FILE) ? DEFAULT_EXTERNAL_FILE : null;
    }
    return Path.of(customFile.trim());
  }

  private static Properties loadExternalFile(final Path externalFile) {
    final Properties props = new Properties();
    if (externalFile == null) {
      return props;
    }
    if (!Files.isRegularFile(externalFile)) {
      throw ConfigurationException.becauseLoadFailed(
          new FileNotFoundException("External configuration file not found: " + externalFile));
    }
    try (final Reader reader = Files.newBufferedReader(externalFile, StandardCharsets.UTF_8)) {
      props.load(reader);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  static String toEnvironmentName(final String key) {
    return key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
  }

  private String find(final String key) {
    final String fromEnvironment = environment.apply(toEnvironmentName(key));
    if (fromEnvironment != null && !fromEnvironment.isBlank()) {
      return fromEnvironment;
    }
    final String fromExternalFile = externalProperties.getProperty(key);
    if (fromExternalFile != null) {
      return fromExternalFile;
    }
    return properties.getProperty(key);
  }

  public String get(final String key) {
    final String value = find(key);
    Objects.requireNonNull(value, "Property not found in " + PROPERTIES_FILE + ": " + key);
    return value;
  }

  /** Para claves opcionales: devuelve {@code defaultValue} si la clave no está configurada. */
  public String getOrDefault(final String key, final String defaultValue) {
    final String value = find(key);
    return value == null ? defaultValue : value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }
}
