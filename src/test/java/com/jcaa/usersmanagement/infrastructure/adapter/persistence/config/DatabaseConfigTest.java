package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("DatabaseConfig")
class DatabaseConfigTest {

  @Test
  @DisplayName("Sin sslMode conserva la URL local original del proyecto")
  void shouldKeepTheOriginalLocalUrl() {
    final DatabaseConfig config = new DatabaseConfig("localhost", 3306, "crud_usuarios", "root", "x");

    assertEquals(
        "jdbc:mysql://localhost:3306/crud_usuarios?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
        config.buildJdbcUrl());
  }

  @Test
  @DisplayName("Con sslMode REQUIRED usa conexión cifrada con tiempos de espera (base remota)")
  void shouldBuildSecureUrlForRemoteDatabase() {
    final DatabaseConfig config =
        new DatabaseConfig("gateway01.example.tidbcloud.com", 4000, "censo", "u", "p", "verify_identity");

    final String url = config.buildJdbcUrl();

    assertAll(
        () -> assertTrue(url.startsWith("jdbc:mysql://gateway01.example.tidbcloud.com:4000/censo?")),
        () -> assertTrue(url.contains("sslMode=VERIFY_IDENTITY")),
        () -> assertTrue(url.contains("connectTimeout=10000")),
        () -> assertFalse(url.contains("useSSL=false")));
  }

  @Test
  @DisplayName("sslMode DISABLED (en cualquier mayúscula) equivale a la conexión local")
  void shouldTreatDisabledAsLocal() {
    final DatabaseConfig config = new DatabaseConfig("localhost", 3306, "db", "u", "p", "disabled");

    assertTrue(config.buildJdbcUrl().contains("useSSL=false"));
  }
}
