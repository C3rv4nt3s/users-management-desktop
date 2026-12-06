# users-menagement-desktop-hezagonal-ddd
Ejemplo de una aplicación Desktop que hace CRUDL y control de acceso de Usuarios, escrita en Java,  arquitectura Hexagonal y enfoque DDD, usando buenas practicas y Clean code
Este es un ejemplo de Proyecto Java con hexagonal para los alumnos de UdeC

---

## Extensión del proyecto: entidad `Municipality` (CEA – Censo de población)

**Estudiante:** Alexander Junior Cervantes De La Ossa · **Código:** 7502520044  
**Asignatura:** Desarrollo de Software (Universidad de Cartagena) · **Tutor:** John Carlos Arrieta

Se agregó el CRUDL de la entidad **Municipality** (municipio) del caso de estudio asignado (Censo de población),
siguiendo la misma estructura de capas, convenciones de nombres y patrones del módulo `User`.
La entidad `Municipality` es el catálogo que necesita la historia de usuario HU-001 de la Unidad 1
("Requiere el catálogo de municipios cargado").

### Modelo de dominio

| Campo | Tipo (Value Object) | Regla |
|---|---|---|
| `id` | `MunicipalityId` | Código de 5 dígitos (2 de provincia + 3 de municipio, ej. `13034`) |
| `name` | `MunicipalityName` | Obligatorio, mínimo 3 caracteres |
| `provinceName` | `ProvinceName` | Obligatorio, mínimo 3 caracteres |

El código de provincia (`provinceCode()`) se deriva de los dos primeros dígitos del id.

### Arquitectura hexagonal aplicada

| Concepto | Dónde está |
|---|---|
| Entidad y Value Objects | `domain/model/MunicipalityModel`, `domain/valueobject/Municipality*`, `ProvinceName` |
| Excepciones de dominio | `domain/exception/*Municipality*Exception`, `InvalidProvinceNameException` |
| Eventos de dominio | `domain/event/Municipality{Created,Updated,Deleted}DomainEvent` |
| **Puertos de entrada** (casos de uso) | `application/port/in/{Create,Update,Delete,GetById,GetAll}Municipality*UseCase` |
| **Puertos de salida** | `application/port/out/{Save,Update,Delete,GetById,GetAll}Municipality*Port` |
| Servicios (implementan los casos de uso) | `application/service/*MunicipalityService` |
| **Adaptador de salida (memoria)** | `infrastructure/adapter/persistence/repository/MunicipalityRepositoryInMemory` |
| **Adaptador de entrada (CLI)** | `infrastructure/entrypoint/desktop/{controller,dto,mapper,cli}` |
| Composición de dependencias | `infrastructure/config/DependencyContainer` |

### Flujo de ejecución (crear un municipio)

`CLI (CreateMunicipalityHandler)` → `MunicipalityController` → `MunicipalityDesktopMapper` →
`CreateMunicipalityUseCase` (puerto de entrada) → `CreateMunicipalityService` →
`SaveMunicipalityPort` (puerto de salida) → `MunicipalityRepositoryInMemory` (adaptador de memoria).

El dominio y la aplicación **no conocen** la CLI ni el almacenamiento: para cambiar la persistencia (por ejemplo,
a MySQL o Firebase) solo se escribe otro adaptador que implemente los mismos puertos de salida.

### Uso (CLI)

Al ejecutar la aplicación, el menú incluye las nuevas opciones:

```
[7]  List all municipalities
[8]  Find municipality by ID
[9]  Create municipality
[10] Update municipality
[11] Delete municipality
```

Los casos de uso originales de `User` (opciones 1 a 6) siguen funcionando sin cambios.
Los municipios se guardan en memoria: se pierden al cerrar la aplicación.

### Pruebas

```bash
mvn test
```


---

## Unidad 3: entidad `Province` con adaptador MySQL (JDBC, sin ORM)

Se agregó el CRUDL de la entidad **Province** (provincia) del caso de estudio (Censo de población),
persistida en una base de datos relacional **local** (MySQL) con JDBC puro (`PreparedStatement`), **sin ORM**.
`Province` es la entidad padre de `Municipality`: el código de 2 dígitos de la provincia es el prefijo del
código del municipio (`13` → `13034`) y el método `ProvinceModel.includes(MunicipalityId)` expresa esa regla.

La tabla `provincias` corresponde a la tabla PROVINCIAS del **Modelo Relacional** del Censo
(`codigo_provincia` PK, `nombre_provincia`).

### Capas y archivos principales

| Capa | Clases |
|---|---|
| Dominio | `ProvinceModel`, `ProvinceId` (código de 2 dígitos), `ProvinceName`, `InvalidProvinceIdException`, `ProvinceNotFoundException`, `ProvinceAlreadyExistsException` |
| Puertos de entrada | `application/port/in/{Create,Update,Delete,GetById,GetAll}Province*UseCase` |
| Puertos de salida | `application/port/out/{Save,Update,Delete,GetById,GetAll}Province*Port` |
| Servicios | `application/service/*ProvinceService` |
| **Adaptador de persistencia (MySQL)** | `infrastructure/adapter/persistence/repository/ProvinceRepositoryMySQL` + `entity/ProvinceEntity`, `dto/ProvincePersistenceDto`, `mapper/ProvincePersistenceMapper` |
| Adaptador de entrada (CLI) | `ProvinceController`, `ProvinceDesktopMapper`, DTOs, `ProvinceResponsePrinter`, handlers `*ProvinceHandler` |

### Base de datos

El script tipo *backup* está en [`database/backup_users_management.sql`](database/backup_users_management.sql)
(crea la base `crud_usuarios`, las tablas `users` y `provincias` y los datos de prueba):

```bash
mysql -u root -p < database/backup_users_management.sql
```

Luego configura tu conexión local en `src/main/resources/application.properties`
(`db.host`, `db.port`, `db.name=crud_usuarios`, `db.username`, `db.password`).
Usuario de prueba: `admin@example.com` / `Admin1234!`.

### Menú de la CLI

```
[12] List all provinces        [13] Find province by code
[14] Create province           [15] Update province
[16] Delete province
```

Los casos de uso de `User` (1–6) y de `Municipality` (7–11) siguen funcionando sin cambios.


---

## Examen final (Unidad 4): consultas, reportes y notificaciones

La aplicación de consola ahora responde preguntas del Caso de Estudio Asignado (**Censo de población**) contra una
**base de datos relacional remota**, exporta los resultados a **JSON, Excel y PDF** (patrón **Strategy**) y envía una
**notificación por correo** (SMTP, Brevo). Los casos de uso de `User` (1–6), `Municipality` (7–11) y `Province` (12–16)
siguen funcionando igual; lo nuevo está en la opción **[17] Census queries, exports and email notification**.

### Dónde está cada evidencia

| Evidencia | Ubicación |
|---|---|
| DER (notación de Chen) | [`docs/der_censo.png`](docs/der_censo.png) |
| Modelo Relacional y reglas DER → MR | [`docs/modelo_relacional.png`](docs/modelo_relacional.png), [`docs/modelo_relacional.md`](docs/modelo_relacional.md) |
| Script DDL | [`database/01_ddl.sql`](database/01_ddl.sql) |
| Script DML (datos de prueba) | [`database/02_dml_datos_prueba.sql`](database/02_dml_datos_prueba.sql) |
| Plantilla de configuración (sin secretos) | [`config/application.example.properties`](config/application.example.properties) |
| SQL de las consultas | `infrastructure/adapter/persistence/repository/CensusQueryRepositoryMySQL.java` |

### Consultas implementadas

Numeración y enunciados originales del listado de consultas del CEA. Todas usan SQL + JDBC (`PreparedStatement`,
sin ORM). Los resultados esperados corresponden a los datos de `02_dml_datos_prueba.sql`.

| # | Enunciado original | Filtros | Tipo | Resultado esperado con los datos de prueba |
|---|---|---|---|---|
| 4 | Seleccionar la edad promedio de todas las personas. | `fecha_referencia` (opcional, AAAA-MM-DD; vacío = hoy) | Agregación (`AVG`, `COUNT`) | Con `2026-11-15`: **edad_promedio = 37.9**, total_personas = 20 |
| 13 | Seleccionar todas las personas de un municipio específico. | `codigo_municipio` (5 dígitos) | Filtro parametrizado + cruce de 6 tablas | Con `13034` (Ciudad Real): **7 personas** (Ana García Ruiz, Carmen Jiménez Alonso, Lucía Martín Soto, Tomás Ortega Blanco, Carlos Pérez Gómez, Marta Sánchez Díaz, Hugo Vargas Peña) |
| 14 | Contar cuántas personas están registradas en un municipio. | `codigo_municipio` | Agregación (`COUNT` + `GROUP BY`) + cruce | `13034` → **7**; `41091` (Sevilla) → **2** |
| 15 | Seleccionar a todas las personas de un país extranjero. | `pais` (texto, sin distinguir mayúsculas) | Filtro parametrizado + cruce `personas`–`residencia` | `Francia` → **2** (Valentina Castro Molina, Carlos Pérez Gómez); `Argentina` → 1; `México` → 1 |
| 18 | Encontrar la persona más joven registrada en un municipio. | `codigo_municipio` | Filtro + cruce + subconsulta `MAX` | `28079` (Madrid) → **Javier Ruiz Navarro** (2001-01-25); `13034` → **Lucía Martín Soto** (2010-02-20) |
| 26 | Seleccionar todas las personas que residen en el mismo municipio en el que están censadas. | — | Cruce empadronamiento ↔ residencia | **14 personas** (de 20: 4 viven en el extranjero y 2 en otro municipio) |

Códigos de municipio de prueba: `13034` Ciudad Real, `13001` Alcázar de San Juan, `28079` Madrid, `08019` Barcelona, `41091` Sevilla.

### 1. Base de datos remota

Se usa un servicio **compatible con MySQL**, así que el adaptador JDBC es el mismo y solo cambia la configuración.

**Opción recomendada: TiDB Cloud (plan gratuito)**
1. Crea un clúster gratuito en TiDB Cloud y, en *Connect*, copia el host, el puerto (`4000`), el usuario (tiene un prefijo, ej. `xxxx.root`) y la contraseña.
2. En el editor SQL del servicio ejecuta `CREATE DATABASE censo;` y luego, sobre esa base, el contenido de
   `database/01_ddl.sql` y después `database/02_dml_datos_prueba.sql`. También puedes usar MySQL Workbench o el cliente `mysql`.
3. Usa `db.ssl.mode=VERIFY_IDENTITY` (conexión cifrada; el certificado de TiDB Cloud es de una autoridad pública).

**Alternativa: Aiven for MySQL** → base `defaultdb`, el puerto que indique el servicio y `db.ssl.mode=REQUIRED`
(cifrado; Aiven firma con su propia CA).

Para una base **local** basta `db.ssl.mode=DISABLED` (o no definir la clave).

### 2. Configuración (credenciales fuera del repositorio)

Las credenciales **no** se guardan en el repositorio. `AppProperties.withExternalOverrides()` busca cada clave en este orden:
1. **Variable de entorno** — la clave en mayúsculas con `_` (`db.password` → `DB_PASSWORD`).
2. **Archivo externo** — el que indique la variable `USERS_MANAGEMENT_CONFIG` o, por defecto,
   `~/.users-management/application.properties` (en Windows: `C:\Users\<usuario>\.users-management\application.properties`).
3. `src/main/resources/application.properties` — solo valores de ejemplo.

Copia `config/application.example.properties` a esa ruta externa y complétala. Parámetros:

| Clave | Variable de entorno | Ejemplo / descripción |
|---|---|---|
| `db.host` | `DB_HOST` | host del servicio remoto |
| `db.port` | `DB_PORT` | `4000` (TiDB) |
| `db.name` | `DB_NAME` | `censo` |
| `db.username` / `db.password` | `DB_USERNAME` / `DB_PASSWORD` | credenciales del servicio |
| `db.ssl.mode` | `DB_SSL_MODE` | `VERIFY_IDENTITY` (TiDB), `REQUIRED` (Aiven), `DISABLED` (local) |
| `smtp.host` / `smtp.port` | `SMTP_HOST` / `SMTP_PORT` | `smtp-relay.brevo.com` / `587` |
| `smtp.username` / `smtp.password` | `SMTP_USERNAME` / `SMTP_PASSWORD` | login SMTP y clave SMTP de Brevo |
| `smtp.from.address` / `smtp.from.name` | `SMTP_FROM_ADDRESS` / `SMTP_FROM_NAME` | remitente **verificado** en Brevo |
| `reports.output.dir` | `REPORTS_OUTPUT_DIR` | carpeta de los archivos exportados (por defecto `reports`) |
| `reports.notify.to` | `REPORTS_NOTIFY_TO` | correo de prueba que se propone para la notificación |

Usuario de prueba de la aplicación (incluido en el DML): `admin@example.com` / `Admin1234!`.

### 3. Exportación (patrón Strategy)

- **Contrato común:** `application/port/out/ReportExporterPort` (`format()` y `export(result, file)`).
- **Estrategias:** `infrastructure/adapter/export/JsonReportExporter` (Jackson), `ExcelReportExporter` (`.xlsx` escrito
  con `java.util.zip` por `XlsxWorkbookWriter`) y `PdfReportExporter` (OpenPDF).
- **Contexto:** `application/service/ExportReportService` recibe todas las estrategias, elige la del formato pedido y
  genera `reports/consulta-<número>-<fecha-hora>.<ext>`.

### 4. Notificación por correo (Brevo)

`NotifyReportGeneratedService` reutiliza el puerto `EmailSenderPort` y el adaptador SMTP `JavaMailEmailSenderAdapter`.
El correo lleva solo el **nombre de la consulta, la fecha, el formato, la cantidad de registros y el nombre del archivo**:
nunca datos personales ni contraseñas. Plantilla: `src/main/resources/templates/report-generated.html`.

### 5. Manejo de fallos

- **La base remota no responde:** la consulta abre su propia conexión (con tiempos de espera de 10 s para conectar y
  60 s de lectura). Si falla, la consola muestra `[ERROR] The database did not respond…` y vuelve al menú. Para
  probarlo: inicia la aplicación, desconecta la red y ejecuta una consulta; al reconectar, vuelve a funcionar.
- **Falla el correo:** el archivo exportado **se conserva** y se muestran por separado
  `[OK] Export: …` y `[ERROR] Notification: …`, más un resumen `Export: OK | Notification: FAILED`. Para probarlo:
  pon una clave SMTP incorrecta (por ejemplo, la variable `SMTP_PASSWORD=incorrecta`) y vuelve a ejecutar.
  El envío falla en máximo 15 s porque el adaptador SMTP tiene tiempos de espera.

### 6. Recorrido de una consulta en el código (de la consola al JDBC)

`MenuOption.CENSUS_REPORTS` → `CensusReportsHandler` (lee número y filtros) → `ReportController.runQuery` →
`RunCensusQueryUseCase` (**puerto de entrada**) → `RunCensusQueryService` (valida filtros con `CensusQuery`/`QueryFilter`
del dominio) → `RunCensusQueryPort` (**puerto de salida**) → `CensusQueryRepositoryMySQL` (**adaptador JDBC**,
`PreparedStatement`) → `QueryResultModel` → `QueryResultPrinter`. Después, `ExportReportUseCase` → estrategia de
exportación y `NotifyReportGeneratedUseCase` → `EmailSenderPort` → `JavaMailEmailSenderAdapter` (**adaptador SMTP**).

### 7. Pruebas

```bash
mvn test
```
