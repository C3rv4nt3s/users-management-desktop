-- ============================================================================
-- DDL — Censo de población (CEA) + módulo de usuarios
-- Compatible con MySQL 8.x, MariaDB 10.x, TiDB Cloud y Aiven for MySQL.
-- No contiene CREATE DATABASE ni USE: ejecútalo sobre la base que te entregue el proveedor
-- (ej. "defaultdb" en Aiven, "test" en TiDB Cloud) o sobre una base local vacía.
--
-- Estas tablas son el Modelo Relacional derivado del DER (ver docs/modelo_relacional.md).
-- Orden de ejecución: 01_ddl.sql  →  02_dml_datos_prueba.sql
-- ============================================================================

SET NAMES utf8mb4;

-- Se eliminan primero las tablas hijas para poder re-ejecutar el script sin errores.
DROP TABLE IF EXISTS parentesco;
DROP TABLE IF EXISTS residencia;
DROP TABLE IF EXISTS empadronamiento;
DROP TABLE IF EXISTS personas;
DROP TABLE IF EXISTS tramos_calle;
DROP TABLE IF EXISTS manzanas;
DROP TABLE IF EXISTS distritos;
DROP TABLE IF EXISTS municipios;
DROP TABLE IF EXISTS provincias;
DROP TABLE IF EXISTS users;

-- ----------------------------------------------------------------------------
-- Módulo de usuarios (acceso a la aplicación de consola)
-- ----------------------------------------------------------------------------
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

-- ----------------------------------------------------------------------------
-- Jerarquía territorial: PROVINCIA 1─N MUNICIPIO 1─N DISTRITO 1─N MANZANA 1─N TRAMO_CALLE
-- ----------------------------------------------------------------------------
CREATE TABLE provincias (
    codigo_provincia  CHAR(2)      NOT NULL,
    nombre_provincia  VARCHAR(100) NOT NULL,
    PRIMARY KEY (codigo_provincia)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE municipios (
    codigo_municipio  CHAR(5)      NOT NULL,
    nombre_municipio  VARCHAR(100) NOT NULL,
    codigo_provincia  CHAR(2)      NOT NULL,
    PRIMARY KEY (codigo_municipio),
    CONSTRAINT fk_municipios_provincia
        FOREIGN KEY (codigo_provincia) REFERENCES provincias (codigo_provincia)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE distritos (
    id_distrito       VARCHAR(10)  NOT NULL,
    nombre_distrito   VARCHAR(100) NOT NULL,
    codigo_municipio  CHAR(5)      NOT NULL,
    PRIMARY KEY (id_distrito),
    CONSTRAINT fk_distritos_municipio
        FOREIGN KEY (codigo_municipio) REFERENCES municipios (codigo_municipio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE manzanas (
    id_manzana   VARCHAR(10) NOT NULL,
    id_distrito  VARCHAR(10) NOT NULL,
    PRIMARY KEY (id_manzana),
    CONSTRAINT fk_manzanas_distrito
        FOREIGN KEY (id_distrito) REFERENCES distritos (id_distrito)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tramos_calle (
    id_tramo       VARCHAR(10)  NOT NULL,
    nombre_calle   VARCHAR(100) NOT NULL,
    numero_inicio  INT          NOT NULL,
    numero_fin     INT          NOT NULL,
    paridad        ENUM('Par', 'Impar') NOT NULL,
    id_manzana     VARCHAR(10)  NOT NULL,
    PRIMARY KEY (id_tramo),
    CONSTRAINT fk_tramos_manzana
        FOREIGN KEY (id_manzana) REFERENCES manzanas (id_manzana)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Entidad PERSONA (la edad es un atributo derivado: se calcula, no se almacena)
-- ----------------------------------------------------------------------------
CREATE TABLE personas (
    id_persona         VARCHAR(10)  NOT NULL,
    nombres            VARCHAR(100) NOT NULL,
    apellidos          VARCHAR(100) NOT NULL,
    fecha_nacimiento   DATE         NOT NULL,
    sexo               ENUM('M', 'F') NOT NULL,
    estatura_m         DECIMAL(3,2) NULL,
    nivel_estudios     VARCHAR(50)  NULL,
    situacion_militar  VARCHAR(30)  NULL,
    dni                CHAR(9)      NULL,
    estado_civil       VARCHAR(30)  NULL,
    ocupacion          VARCHAR(80)  NULL,
    grupo_etnico       VARCHAR(50)  NULL,
    PRIMARY KEY (id_persona),
    UNIQUE KEY uq_personas_dni (dni)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Interrelación EMPADRONADO_EN (Persona N:1 Tramo_calle) — población de derecho.
-- Como cada persona tiene un único empadronamiento, id_persona es la clave primaria.
-- El municipio se obtiene por la cadena tramo → manzana → distrito → municipio.
-- ----------------------------------------------------------------------------
CREATE TABLE empadronamiento (
    id_persona      VARCHAR(10) NOT NULL,
    id_tramo        VARCHAR(10) NOT NULL,
    numero          INT         NOT NULL,
    fecha_registro  DATE        NOT NULL,
    PRIMARY KEY (id_persona),
    CONSTRAINT fk_empadronamiento_persona FOREIGN KEY (id_persona) REFERENCES personas (id_persona),
    CONSTRAINT fk_empadronamiento_tramo   FOREIGN KEY (id_tramo)   REFERENCES tramos_calle (id_tramo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Interrelación RESIDE_EN (Persona N:1 Municipio) — población de hecho.
-- Regla (HU-003): vive en un municipio O en el extranjero, nunca ambos.
-- ----------------------------------------------------------------------------
CREATE TABLE residencia (
    id_persona        VARCHAR(10) NOT NULL,
    codigo_municipio  CHAR(5)     NULL,
    pais_extranjero   VARCHAR(80) NULL,
    calle             VARCHAR(100) NOT NULL,
    numero            INT         NOT NULL,
    fecha_inicio      DATE        NOT NULL,
    PRIMARY KEY (id_persona),
    CONSTRAINT fk_residencia_persona   FOREIGN KEY (id_persona)       REFERENCES personas (id_persona),
    CONSTRAINT fk_residencia_municipio FOREIGN KEY (codigo_municipio) REFERENCES municipios (codigo_municipio),
    CONSTRAINT ck_residencia_lugar CHECK (
        (codigo_municipio IS NOT NULL AND pais_extranjero IS NULL)
        OR (codigo_municipio IS NULL AND pais_extranjero IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Interrelación recursiva PARENTESCO (Persona N:M Persona)
-- ----------------------------------------------------------------------------
CREATE TABLE parentesco (
    id_persona           VARCHAR(10) NOT NULL,
    id_persona_familiar  VARCHAR(10) NOT NULL,
    tipo_parentesco      VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_persona, id_persona_familiar),
    CONSTRAINT fk_parentesco_persona  FOREIGN KEY (id_persona)          REFERENCES personas (id_persona),
    CONSTRAINT fk_parentesco_familiar FOREIGN KEY (id_persona_familiar) REFERENCES personas (id_persona)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
