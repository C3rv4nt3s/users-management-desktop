package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import java.util.Locale;

/**
 * Datos de conexión a la base de datos. Con {@code sslMode} = DISABLED se usa la URL local
 * original; con REQUIRED, VERIFY_CA o VERIFY_IDENTITY se usa una conexión cifrada (TLS) con tiempos
 * de espera, necesaria para servicios externos como TiDB Cloud o Aiven.
 */
public record DatabaseConfig(
    String host, int port, String databaseName, String username, String password, String sslMode) {

  public static final String SSL_DISABLED = "DISABLED";

  private static final String URL_TEMPLATE =
      "jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
  private static final String SECURE_URL_TEMPLATE =
      "jdbc:mysql://%s:%d/%s?sslMode=%s&serverTimezone=UTC&connectTimeout=10000&socketTimeout=60000";

  public DatabaseConfig(
      final String host,
      final int port,
      final String databaseName,
      final String username,
      final String password) {
    this(host, port, databaseName, username, password, SSL_DISABLED);
  }

  public String buildJdbcUrl() {
    if (sslMode == null || sslMode.isBlank() || SSL_DISABLED.equalsIgnoreCase(sslMode.trim())) {
      return String.format(URL_TEMPLATE, host, port, databaseName);
    }
    return String.format(
        SECURE_URL_TEMPLATE, host, port, databaseName, sslMode.trim().toUpperCase(Locale.ROOT));
  }
}
