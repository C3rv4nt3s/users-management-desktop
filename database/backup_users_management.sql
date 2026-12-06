-- ============================================================================
-- BACKUP de la base de datos "crud_usuarios"  (MySQL 8.x / MariaDB 10.x)
-- Proyecto : users-management-desktop (Desarrollo de Software - Universidad de Cartagena)
-- Contenido: tabla users (módulo de usuarios) + tabla provincias (Unidad 3, entidad Province)
--
-- Cómo restaurar (crea la base si no existe y carga estructura y datos):
--     mysql -u root -p < database/backup_users_management.sql
--
-- Credenciales de prueba:  admin@example.com  /  Admin1234!
-- ============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS crud_usuarios
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE crud_usuarios;

-- ----------------------------------------------------------------------------
-- Tabla: users
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN', 'MEMBER', 'REVIEWER') NOT NULL,
    status      ENUM('ACTIVE', 'INACTIVE', 'PENDING', 'BLOCKED') NOT NULL DEFAULT 'PENDING',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO users (id, name, email, password, role, status) VALUES
('00000000-0000-0000-0000-000000000001', 'Administrador', 'admin@example.com',
 '$2a$12$4BaCTluoGs23Sy1etOJYwu8RhgQ5xtBUh0J.qKbTxyIS.O8nRxUr6',
 'ADMIN', 'ACTIVE');

-- ----------------------------------------------------------------------------
-- Tabla: provincias  (PROVINCIAS del Modelo Relacional del Censo de población)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS provincias;
CREATE TABLE provincias (
    codigo_provincia  CHAR(2)      NOT NULL PRIMARY KEY,
    nombre_provincia  VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO provincias (codigo_provincia, nombre_provincia) VALUES
('08', 'Barcelona'),
('13', 'Ciudad Real'),
('28', 'Madrid'),
('41', 'Sevilla'),
('46', 'Valencia');

SET FOREIGN_KEY_CHECKS = 1;
