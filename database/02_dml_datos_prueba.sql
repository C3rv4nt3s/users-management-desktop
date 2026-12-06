-- ============================================================================
-- DML — Datos de prueba del Censo de población (CEA)
-- Ejecutar DESPUÉS de 01_ddl.sql. Datos ficticios: no contienen información real de personas.
-- Usuario de prueba de la aplicación:  admin@example.com  /  Admin1234!
-- ============================================================================

SET NAMES utf8mb4;

INSERT INTO users (id, name, email, password, role, status) VALUES
('00000000-0000-0000-0000-000000000001', 'Administrador', 'admin@example.com',
 '$2a$12$4BaCTluoGs23Sy1etOJYwu8RhgQ5xtBUh0J.qKbTxyIS.O8nRxUr6',
 'ADMIN', 'ACTIVE');

INSERT INTO provincias (codigo_provincia, nombre_provincia) VALUES
('08', 'Barcelona'),
('13', 'Ciudad Real'),
('28', 'Madrid'),
('41', 'Sevilla'),
('46', 'Valencia');

INSERT INTO municipios (codigo_municipio, nombre_municipio, codigo_provincia) VALUES
('08019', 'Barcelona', '08'),
('13001', 'Alcázar de San Juan', '13'),
('13034', 'Ciudad Real', '13'),
('28079', 'Madrid', '28'),
('41091', 'Sevilla', '41');

INSERT INTO distritos (id_distrito, nombre_distrito, codigo_municipio) VALUES
('D001', 'Distrito Centro', '13034'),
('D002', 'Distrito Único', '13001'),
('D003', 'Distrito Centro', '28079'),
('D004', 'Eixample', '08019'),
('D005', 'Casco Antiguo', '41091');

INSERT INTO manzanas (id_manzana, id_distrito) VALUES
('M001', 'D001'), ('M002', 'D002'), ('M003', 'D003'), ('M004', 'D004'), ('M005', 'D005');

INSERT INTO tramos_calle (id_tramo, nombre_calle, numero_inicio, numero_fin, paridad, id_manzana) VALUES
('T001', 'Calle Toledo', 1, 99, 'Impar', 'M001'),
('T002', 'Calle Toledo', 2, 100, 'Par', 'M001'),
('T003', 'Calle Mayor', 1, 99, 'Impar', 'M002'),
('T004', 'Calle Mayor', 2, 100, 'Par', 'M002'),
('T005', 'Calle de Alcalá', 1, 99, 'Impar', 'M003'),
('T006', 'Calle de Alcalá', 2, 100, 'Par', 'M003'),
('T007', 'Carrer d''Aragó', 1, 99, 'Impar', 'M004'),
('T008', 'Carrer d''Aragó', 2, 100, 'Par', 'M004'),
('T009', 'Calle Sierpes', 1, 99, 'Impar', 'M005'),
('T010', 'Calle Sierpes', 2, 100, 'Par', 'M005');

INSERT INTO personas (id_persona, nombres, apellidos, fecha_nacimiento, sexo, estatura_m, nivel_estudios, situacion_militar, dni, estado_civil, ocupacion, grupo_etnico) VALUES
('P001', 'Ana', 'García Ruiz', '1985-04-12', 'F', '1.65', 'Universitario', 'N/A', '12345678Z', 'Casada', 'Ingeniera', 'Ninguno'),
('P002', 'Carlos', 'Pérez Gómez', '1990-11-03', 'M', '1.78', 'Secundaria', 'Activa', '87654321X', 'Soltero', 'Comerciante', 'Ninguno'),
('P003', 'Lucía', 'Martín Soto', '2010-02-20', 'F', '1.40', 'Primaria', 'N/A', NULL, 'Soltera', 'Estudiante', 'Ninguno'),
('P004', 'Miguel', 'García López', '1958-07-30', 'M', '1.72', 'Universitario', 'Cumplida', '11223344B', 'Viudo', 'Profesor jubilado', 'Ninguno'),
('P005', 'Elena', 'Torres Vega', '1995-09-15', 'F', '1.60', 'Posgrado', 'N/A', '22334455C', 'Soltera', 'Médica', 'Ninguno'),
('P006', 'Javier', 'Ruiz Navarro', '2001-01-25', 'M', '1.83', 'Bachillerato', 'Activa', '33445566D', 'Soltero', 'Estudiante', 'Ninguno'),
('P007', 'Marta', 'Sánchez Díaz', '1978-12-05', 'F', '1.58', 'Secundaria', 'N/A', '44556677E', 'Divorciada', 'Administrativa', 'Ninguno'),
('P008', 'Pablo', 'García Ortega', '2007-06-18', 'M', '1.70', 'Secundaria', 'N/A', NULL, 'Soltero', 'Estudiante', 'Ninguno'),
('P009', 'Laura', 'Fernández Gil', '1988-03-09', 'F', '1.68', 'Universitario', 'N/A', '55667788F', 'Casada', 'Arquitecta', 'Ninguno'),
('P010', 'Antonio', 'López Moreno', '1949-10-21', 'M', '1.69', 'Primaria', 'Cumplida', '66778899G', 'Casado', 'Agricultor', 'Ninguno'),
('P011', 'Sofía', 'Ramírez Castro', '1999-08-14', 'F', '1.62', 'Universitario', 'N/A', '77889900H', 'Soltera', 'Diseñadora', 'Ninguno'),
('P012', 'Diego', 'Hernández Rubio', '1983-05-27', 'M', '1.85', 'Doctorado', 'Cumplida', '88990011J', 'Casado', 'Investigador', 'Ninguno'),
('P013', 'Carmen', 'Jiménez Alonso', '1965-02-11', 'F', '1.55', 'Secundaria', 'N/A', '99001122K', 'Casada', 'Cocinera', 'Ninguno'),
('P014', 'Raúl', 'Moreno García', '1993-12-30', 'M', '1.77', 'Universitario', 'Activa', '10111213L', 'Soltero', 'Programador', 'Ninguno'),
('P015', 'Isabel', 'Muñoz Prieto', '2012-04-04', 'F', '1.35', 'Primaria', 'N/A', NULL, 'Soltera', 'Estudiante', 'Ninguno'),
('P016', 'Andrés', 'Navarro Cruz', '1975-09-02', 'M', '1.80', 'Posgrado', 'Cumplida', '20212223M', 'Casado', 'Abogado', 'Ninguno'),
('P017', 'Valentina', 'Castro Molina', '2003-07-19', 'F', '1.66', 'Bachillerato', 'N/A', '30313233N', 'Soltera', 'Estudiante', 'Ninguno'),
('P018', 'Tomás', 'Ortega Blanco', '1991-01-08', 'M', '1.74', 'Secundaria', 'Activa', '40414243P', 'Soltero', 'Electricista', 'Ninguno'),
('P019', 'Rosa', 'García Marín', '1969-11-23', 'F', '1.59', 'Primaria', 'N/A', '50515253Q', 'Casada', 'Costurera', 'Ninguno'),
('P020', 'Hugo', 'Vargas Peña', '2008-03-02', 'M', '1.72', 'Secundaria', 'N/A', NULL, 'Soltero', 'Estudiante', 'Ninguno');

INSERT INTO empadronamiento (id_persona, id_tramo, numero, fecha_registro) VALUES
('P001', 'T001', 5, '2015-06-01'),
('P002', 'T002', 12, '2020-02-15'),
('P003', 'T001', 7, '2018-09-10'),
('P004', 'T003', 21, '2005-03-20'),
('P005', 'T005', 33, '2019-01-12'),
('P006', 'T006', 8, '2021-09-01'),
('P007', 'T002', 40, '2012-05-30'),
('P008', 'T004', 14, '2017-10-05'),
('P009', 'T007', 19, '2016-04-22'),
('P010', 'T003', 3, '1998-07-14'),
('P011', 'T005', 11, '2022-02-02'),
('P012', 'T009', 25, '2010-11-11'),
('P013', 'T001', 15, '2001-08-08'),
('P014', 'T006', 22, '2018-03-17'),
('P015', 'T007', 8, '2012-04-30'),
('P016', 'T010', 30, '2008-12-01'),
('P017', 'T008', 6, '2023-09-09'),
('P018', 'T002', 18, '2014-01-20'),
('P019', 'T004', 9, '2003-06-06'),
('P020', 'T001', 29, '2008-03-10');

INSERT INTO residencia (id_persona, codigo_municipio, pais_extranjero, calle, numero, fecha_inicio) VALUES
('P001', '13034', NULL, 'Calle Toledo', 5, '2015-06-01'),
('P002', NULL, 'Francia', 'Rue de Paris', 22, '2022-01-10'),
('P003', '13034', NULL, 'Calle Toledo', 7, '2018-09-10'),
('P004', '13001', NULL, 'Calle Mayor', 21, '2005-03-20'),
('P005', NULL, 'Argentina', 'Avenida Corrientes', 1500, '2023-05-02'),
('P006', '28079', NULL, 'Calle de Alcalá', 8, '2021-09-01'),
('P007', '28079', NULL, 'Calle de Alcalá', 60, '2019-08-15'),
('P008', '13001', NULL, 'Calle Mayor', 14, '2017-10-05'),
('P009', '08019', NULL, 'Carrer d''Aragó', 19, '2016-04-22'),
('P010', '13001', NULL, 'Calle Mayor', 3, '1998-07-14'),
('P011', NULL, 'México', 'Calle Reforma', 100, '2024-02-20'),
('P012', '41091', NULL, 'Calle Sierpes', 25, '2010-11-11'),
('P013', '13034', NULL, 'Calle Toledo', 15, '2001-08-08'),
('P014', '08019', NULL, 'Carrer d''Aragó', 50, '2020-06-01'),
('P015', '08019', NULL, 'Carrer d''Aragó', 8, '2012-04-30'),
('P016', '41091', NULL, 'Calle Sierpes', 30, '2008-12-01'),
('P017', NULL, 'Francia', 'Rue Lafayette', 8, '2024-09-01'),
('P018', '13034', NULL, 'Calle Toledo', 18, '2014-01-20'),
('P019', '13001', NULL, 'Calle Mayor', 9, '2003-06-06'),
('P020', '13034', NULL, 'Calle Toledo', 29, '2008-03-10');

INSERT INTO parentesco (id_persona, id_persona_familiar, tipo_parentesco) VALUES
('P003', 'P001', 'PROGENITOR'),
('P001', 'P003', 'HIJO_A'),
('P015', 'P009', 'PROGENITOR'),
('P009', 'P015', 'HIJO_A'),
('P020', 'P013', 'PROGENITOR'),
('P013', 'P020', 'HIJO_A');
