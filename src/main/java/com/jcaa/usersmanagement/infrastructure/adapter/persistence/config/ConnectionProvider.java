package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Entrega una conexión nueva a la base de datos. El adaptador de consultas abre y cierra una
 * conexión por consulta: si la base remota deja de responder, solo falla esa consulta y la
 * aplicación puede volver al menú y reintentar después.
 */
@FunctionalInterface
public interface ConnectionProvider {
  Connection getConnection() throws SQLException;
}
