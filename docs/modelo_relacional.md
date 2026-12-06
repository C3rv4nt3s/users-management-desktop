# Modelo Relacional del Censo de población (CEA)

| Artefacto | Ubicación |
|---|---|
| Diagrama Entidad-Relación (DER, notación de Chen) | [`docs/der_censo.png`](der_censo.png) |
| Modelo Relacional (diagrama) | [`docs/modelo_relacional.png`](modelo_relacional.png) |
| Script DDL (estructura) | [`database/01_ddl.sql`](../database/01_ddl.sql) |
| Script DML (datos de prueba) | [`database/02_dml_datos_prueba.sql`](../database/02_dml_datos_prueba.sql) |

El Modelo Relacional se obtiene del DER aplicando las reglas de transformación de abajo. Los nombres de
tablas y columnas del script DDL son **exactamente** los del DER, para que los tres artefactos coincidan.

## Reglas de transformación DER → Modelo Relacional

1. **Entidad fuerte → tabla.** Sus atributos son columnas y el atributo identificador (subrayado en el DER) es la clave primaria (PK).
2. **Relación 1:N → clave foránea en el lado N.** Ejemplo: PROVINCIA (1) PERTENECE MUNICIPIO (N) → `municipios.codigo_provincia` es FK a `provincias`.
3. **Relación con atributos propios → tabla propia.** `EMPADRONADO_EN` y `RESIDE_EN` tienen atributos (número, fecha, calle, país…), así que generan las tablas `empadronamiento` y `residencia`.
4. **Participación 1 por persona → la FK de la persona es también la PK.** Cada persona tiene un único empadronamiento y una única residencia, por eso `id_persona` es PK y FK en ambas tablas.
5. **Relación N:M (aquí recursiva) → tabla intermedia** con las dos FK como PK compuesta: `PARENTESCO` → `parentesco(id_persona, id_persona_familiar)`.
6. **Atributo derivado → no se almacena.** La `edad` (óvalo punteado en el DER) se calcula con `TIMESTAMPDIFF(YEAR, fecha_nacimiento, fecha_referencia)`.

## Tablas resultantes

PK en **negrita**, FK en *cursiva*.

- PROVINCIAS(**codigo_provincia**, nombre_provincia)
- MUNICIPIOS(**codigo_municipio**, nombre_municipio, *codigo_provincia*)
- DISTRITOS(**id_distrito**, nombre_distrito, *codigo_municipio*)
- MANZANAS(**id_manzana**, *id_distrito*)
- TRAMOS_CALLE(**id_tramo**, nombre_calle, numero_inicio, numero_fin, paridad, *id_manzana*)
- PERSONAS(**id_persona**, nombres, apellidos, fecha_nacimiento, sexo, estatura_m, nivel_estudios, situacion_militar, dni, estado_civil, ocupacion, grupo_etnico)
- EMPADRONAMIENTO(***id_persona***, *id_tramo*, numero, fecha_registro) — población de derecho
- RESIDENCIA(***id_persona***, *codigo_municipio*, pais_extranjero, calle, numero, fecha_inicio) — población de hecho; `CHECK`: municipio **o** país, nunca ambos (HU-003)
- PARENTESCO(***id_persona***, ***id_persona_familiar***, tipo_parentesco)

El municipio en el que está **censada** una persona se obtiene recorriendo
`empadronamiento → tramos_calle → manzanas → distritos → municipios`, porque en el DER la persona se empadrona en un
tramo de calle. Así no se repite el municipio en `empadronamiento`, lo que evita inconsistencias.

## Tablas que usa cada consulta implementada

| Consulta | Tablas |
|---|---|
| #4 Edad promedio | `personas` |
| #13 Personas de un municipio | `personas`, `empadronamiento`, `tramos_calle`, `manzanas`, `distritos`, `municipios` |
| #14 Contar personas en un municipio | `municipios`, `distritos`, `manzanas`, `tramos_calle`, `empadronamiento` |
| #15 Personas de un país extranjero | `personas`, `residencia` |
| #18 Persona más joven de un municipio | igual que #13, con subconsulta `MAX(fecha_nacimiento)` |
| #26 Residen donde están censadas | igual que #13, más `residencia` |

## Notas

- La tabla `users` pertenece al módulo de acceso de la aplicación (repositorio base), no al DER del Censo. Se incluye en
  los mismos scripts porque la aplicación completa se ejecuta contra una sola base de datos.
- En la hoja de cálculo de la actividad de Bases de Datos (base de datos manual) la hoja de empadronamiento repetía el
  código del municipio y la calle por comodidad. En este Modelo Relacional normalizado esos datos se obtienen a partir
  del tramo de calle, como indica el DER.
