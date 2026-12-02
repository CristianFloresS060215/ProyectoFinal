-- =====================================================================
--  PROYECTO FINAL - PARTE 2: IMPLEMENTACION DE LA BASE DE DATOS
--  Script 2: Insercion de datos de muestra (PostgreSQL)
--
--  Ejecucion (psql):   psql -U postgres -d hospital_db -f 02_insertar_datos.sql
--  IMPORTANTE: ejecutar sobre la base recien creada con el script 1.
--  Las claves se generan con IDENTITY (1, 2, 3...), por eso los INSERT
--  hijos hacen referencia a esos numeros en el mismo orden de carga.
-- =====================================================================
SET client_encoding = 'UTF8';

BEGIN;

-- ---------- 1. departamentos (8) ----------
INSERT INTO departamentos (nombre_departamento, descripcion) VALUES
('Urgencias',        'Atencion inmediata las 24 horas'),
('Cardiologia',      'Diagnostico y tratamiento de enfermedades del corazon'),
('Pediatria',        'Atencion medica de ninos y adolescentes'),
('Cirugia General',  'Procedimientos quirurgicos generales'),
('Traumatologia',    'Lesiones del sistema musculo-esqueletico'),
('Medicina Interna', 'Atencion integral del paciente adulto'),
('Administracion',   'Gestion administrativa, caja y recepcion'),
('Laboratorio',      'Analisis clinicos y apoyo diagnostico');

-- ---------- 2. habitaciones (8) ----------
-- La ocupacion real se obtiene de la tabla ocupaciones.
INSERT INTO habitaciones (num_habitacion, capacidad, estado_habitacion) VALUES
('101', 1, 'Disponible'),
('102', 1, 'Disponible'),
('103', 2, 'Disponible'),
('201', 1, 'Disponible'),
('202', 2, 'Disponible'),
('203', 1, 'Fuera de servicio'),
('301', 1, 'Disponible'),
('302', 1, 'Mantenimiento');

-- ---------- 3. empleados (8) ----------
INSERT INTO empleados (nombre, apellidos, genero, nombre_departamento, fecha_nacimiento, cualificaciones, titulo_trabajo) VALUES
('Ricardo',      'Mendoza Salazar',   'Masculino', 'Cardiologia',      '1978-03-14', 'Especialidad en Cardiologia, cedula 7845123',            'Cardiologo'),
('Laura',        'Gutierrez Rios',    'Femenino',  'Pediatria',        '1982-07-22', 'Especialidad en Pediatria, cedula 8123456',              'Pediatra'),
('Jorge',        'Ramirez Castillo',  'Masculino', 'Urgencias',        '1985-11-02', 'Medico cirujano, cedula 9012345',                        'Medico General'),
('Patricia',     'Herrera Lozano',    'Femenino',  'Cirugia General',  '1975-01-30', 'Especialidad en Cirugia General, cedula 6543210',        'Cirujana General'),
('Ana Sofia',    'Morales Perez',     'Femenino',  'Medicina Interna', '1990-05-18', 'Licenciatura en Enfermeria, curso de terapia intensiva', 'Enfermera Jefa'),
('Carlos',       'Vega Torres',       'Masculino', 'Administracion',   '1988-09-09', 'Licenciatura en Administracion de Empresas',             'Administrador Hospitalario'),
('Daniela',      'Ortiz Navarro',     'Femenino',  'Laboratorio',      '1993-12-25', 'Quimica clinica',                                        'Tecnico de Laboratorio'),
('Miguel Angel', 'Flores Duran',      'Masculino', 'Traumatologia',    '1980-04-03', 'Especialidad en Traumatologia y Ortopedia, cedula 7001122', 'Traumatologo');

-- ---------- 4. pacientes (8) ----------
INSERT INTO pacientes (nombre, apellidos, genero, fecha_nacimiento, nss, tel_celular, tel_trabajo, nombre_contacto, telefono_contacto) VALUES
('Juan',           'Perez Soto',       'Masculino', '1965-02-11', '12345678901', '3311223344', '3336001122', 'Rosa Soto',       '3311998877'),
('Maria Fernanda', 'Lopez Cruz',       'Femenino',  '1990-06-30', '23456789012', '3322334455', NULL,         'Pedro Lopez',     '3322001100'),
('Luis Alberto',   'Martinez Gomez',   'Masculino', '2015-09-05', '34567890123', NULL,         NULL,         'Claudia Gomez',   '3333445566'),
('Sofia',          'Hernandez Ruiz',   'Femenino',  '1972-12-19', '45678901234', '3344556677', '3338002233', 'Mario Hernandez', '3344990011'),
('Roberto',        'Sanchez Diaz',     'Masculino', '1958-08-27', '56789012345', '3355667788', NULL,         'Elena Diaz',      '3355112233'),
('Elena',          'Garcia Mora',      'Femenino',  '2001-04-16', '67890123456', '3366778899', NULL,         'Ana Mora',        '3366445577'),
('Diego',          'Torres Vargas',    'Masculino', '1995-10-08', '78901234567', '3377889900', '3339004455', 'Lucia Vargas',    '3377556688'),
('Carmen',         'Jimenez Ortega',   'Femenino',  '1949-01-23', NULL,          NULL,         NULL,         NULL,              NULL);

-- ---------- 5. direcciones (18: empleados 1-9, pacientes 10-18) ----------
-- Empleado 1 y paciente 1 tienen historial (una direccion anterior y una vigente).
INSERT INTO direcciones (empleado_id, paciente_id, numero_calle_colonia, ciudad_estado, codigo_postal, fecha_inicio, fecha_fin) VALUES
(1, NULL, '15, Calle Allende, Oblatos',               'Guadalajara, Jalisco', '44700', '2015-01-01', '2020-06-30'),
(1, NULL, '120, Av. Reforma, Centro',                 'Guadalajara, Jalisco', '44100', '2020-07-01', NULL),
(2, NULL, '45, Calle Hidalgo, Americana',             'Guadalajara, Jalisco', '44160', '2018-03-15', NULL),
(3, NULL, '890, Av. Vallarta, Arcos Vallarta',        'Guadalajara, Jalisco', '44130', '2019-08-01', NULL),
(4, NULL, '33, Calle Morelos, Chapalita',             'Zapopan, Jalisco',     '45040', '2012-05-20', NULL),
(5, NULL, '210, Av. Patria, Jardines Universidad',    'Zapopan, Jalisco',     '45110', '2021-02-01', NULL),
(6, NULL, '18, Calle Juarez, Centro',                 'Tlaquepaque, Jalisco', '45500', '2017-09-10', NULL),
(7, NULL, '77, Av. Lopez Mateos, Chapalita',          'Zapopan, Jalisco',     '45030', '2022-01-15', NULL),
(8, NULL, '402, Calle Libertad, Lafayette',           'Guadalajara, Jalisco', '44140', '2016-11-30', NULL),
(NULL, 1, '21, Calle Corona, Centro',                 'Guadalajara, Jalisco', '44100', '2005-01-01', '2019-12-31'),
(NULL, 1, '56, Calle Independencia, Santa Tere',      'Guadalajara, Jalisco', '44600', '2020-01-01', NULL),
(NULL, 2, '301, Av. Alcalde, Jardines Alcalde',       'Guadalajara, Jalisco', '44298', '2018-06-01', NULL),
(NULL, 3, '9, Calle Rio Nilo, Atlas',                 'Guadalajara, Jalisco', '44870', '2015-09-05', NULL),
(NULL, 4, '144, Av. Colon, Echeverria',               'Guadalajara, Jalisco', '44970', '2010-03-12', NULL),
(NULL, 5, '87, Calle Mexico, Providencia',            'Guadalajara, Jalisco', '44630', '2000-07-01', NULL),
(NULL, 6, '250, Av. Aviacion, Las Aguilas',           'Zapopan, Jalisco',     '45080', '2023-01-10', NULL),
(NULL, 7, '63, Calle Zaragoza, Tonala Centro',        'Tonala, Jalisco',      '45400', '2019-05-05', NULL),
(NULL, 8, '510, Av. Inglaterra, Verde Valle',         'Guadalajara, Jalisco', '44550', '1990-04-20', NULL);

-- ---------- 6. ingresos (11) ----------
-- 1, 2, 5, 6 y 9 finalizados; 3, 4, 7, 8, 10 y 11 activos.
-- Ingresos 5, 6 y 9 son ambulatorios. El ingreso 11 aun no tiene responsable ni cuenta.
INSERT INTO ingresos (paciente_id, nombre_departamento, empleado_id, condicion, fecha_admision, fecha_alta, ambulatorio, peso, altura, estado_ingreso, descripcion, estado_cuenta, fecha_emision, fecha_pago) VALUES
(1, 'Cardiologia',      1, 'Infarto agudo de miocardio',        '2026-10-20 08:30', '2026-10-27 12:00', FALSE, 82.50, 1.75, 'Finalizado', 'Ingreso por urgencias, se realizo cateterismo',   'Pagada',     '2026-10-27 12:30', '2026-10-30 10:00'),
(2, 'Medicina Interna', 3, 'Neumonia adquirida en comunidad',   '2026-10-25 14:10', '2026-10-30 10:00', FALSE, 61.00, 1.62, 'Finalizado', 'Tratamiento con antibiotico intravenoso',        'Pagada',     '2026-10-30 10:30', '2026-11-02 11:00'),
(3, 'Pediatria',        2, 'Bronquiolitis',                     '2026-11-01 09:00', NULL,               FALSE, 28.40, 1.30, 'Activo',     'Requiere nebulizaciones cada 6 horas',          'Pendiente',  '2026-11-01 09:30', NULL),
(4, 'Cirugia General',  4, 'Apendicitis aguda',                 '2026-11-03 07:45', NULL,               FALSE, 70.20, 1.60, 'Activo',     'Postoperatorio de apendicectomia',              'Pendiente',  '2026-11-03 08:00', NULL),
(5, 'Cardiologia',      1, 'Hipertension arterial',             '2026-11-05 10:20', '2026-11-05 13:00', TRUE,  90.00, 1.70, 'Finalizado', 'Control y ajuste de medicamento',                'Pagada',     '2026-11-05 13:00', '2026-11-05 13:15'),
(6, 'Urgencias',        3, 'Esguince de tobillo',               '2026-11-04 18:30', '2026-11-04 20:00', TRUE,  58.00, 1.65, 'Finalizado', 'Vendaje y reposo',                              'Pagada',     '2026-11-04 20:00', '2026-11-04 20:10'),
(7, 'Traumatologia',    8, 'Fractura de tibia',                 '2026-11-02 16:00', NULL,               FALSE, 78.00, 1.82, 'Activo',     'Cirugia con fijacion interna',                  'Pendiente',  '2026-11-02 16:30', NULL),
(8, 'Medicina Interna', 3, 'Insuficiencia respiratoria',        '2026-11-06 22:15', NULL,               FALSE, 55.50, 1.55, 'Activo',     'Soporte ventilatorio',                          'Pendiente',  '2026-11-06 22:30', NULL),
(1, 'Cardiologia',      1, 'Control post-infarto',              '2026-11-06 09:00', '2026-11-06 10:00', TRUE,  81.80, 1.75, 'Finalizado', 'Revision de seguimiento',                        'Pagada',     '2026-11-06 10:00', '2026-11-06 10:10'),
(2, 'Urgencias',        3, 'Dolor abdominal',                   '2026-11-07 06:50', NULL,               FALSE, 60.50, 1.62, 'Activo',     'En observacion',                                'Pendiente',  '2026-11-07 07:00', NULL),
(5, 'Urgencias',     NULL, 'Dolor toracico',                    '2026-11-07 08:00', NULL,               FALSE, NULL,  NULL, 'Activo',     'En espera de asignacion de medico responsable', 'Sin cuenta', NULL,               NULL);

-- ---------- 7. ocupaciones (8) ----------
-- Los ingresos ambulatorios (5, 6 y 9) no ocupan habitacion.
-- El trigger valida estado, capacidad y traslapes al insertar.
INSERT INTO ocupaciones (ingreso_id, num_habitacion, fecha_entrada, fecha_salida) VALUES
(1, '301', '2026-10-20 08:45', '2026-10-22 09:00'),
(1, '101', '2026-10-22 09:00', '2026-10-27 12:00'),
(2, '103', '2026-10-25 15:00', '2026-10-30 10:00'),
(3, '103', '2026-11-01 09:30', NULL),
(4, '201', '2026-11-03 11:00', NULL),
(7, '101', '2026-11-02 17:00', NULL),
(8, '301', '2026-11-06 23:00', NULL),
(10,'102', '2026-11-07 07:30', NULL);

-- ---------- 8. conceptos (catalogo de servicios y precios) ----------
-- IDs generados en el orden de insercion, sobre una base nueva.
-- Precios de muestra unificados: individual 2200.00 y doble 2800.00.
-- Se toma el primer precio registrado en el archivo original para cada concepto.
INSERT INTO conceptos (concepto, unidad_medida, precio_unitario) VALUES
('Servicio de hospitalizacion terapia intensiva', 'Dia', 6500.00),
('Servicio de hospitalizacion individual', 'Dia', 2200.00),
('Consulta cardiologia', 'Consulta', 1800.00),
('Estudios de laboratorio', 'Estudio', 350.00),
('Cateterismo cardiaco', 'Procedimiento', 28000.00),
('Servicio de hospitalizacion doble', 'Dia', 2800.00),
('Radiografia de torax', 'Estudio', 600.00),
('Antibiotico intravenoso (Ceftriaxona)', 'Dosis', 180.00),
('Nebulizaciones', 'Sesion', 250.00),
('Consulta pediatria', 'Consulta', 1200.00),
('Apendicectomia laparoscopica', 'Procedimiento', 35000.00),
('Anestesia general', 'Procedimiento', 8000.00),
('Electrocardiograma', 'Estudio', 600.00),
('Consulta urgencias', 'Consulta', 900.00),
('Radiografia de tobillo', 'Estudio', 500.00),
('Vendaje elastico', 'Pieza', 250.00),
('Cirugia ortopedica (fijacion interna)', 'Procedimiento', 42000.00),
('Yeso / ferula', 'Pieza', 1500.00),
('Ventilacion mecanica', 'Dia', 9000.00),
('Gasometria arterial', 'Estudio', 450.00),
('Ultrasonido abdominal', 'Estudio', 1400.00),
('Solucion intravenosa Hartmann 1000 ml', 'Pieza', 120.00);

-- ---------- 9. cargos (29; precio, unidad y total automaticos) ----------
INSERT INTO cargos (ingreso_id, concepto_id, cantidad) VALUES
-- Ingreso 1
(1, 1, 2), -- Servicio de hospitalizacion terapia intensiva
(1, 2, 5), -- Servicio de hospitalizacion individual
(1, 3, 1), -- Consulta cardiologia
(1, 4, 5), -- Estudios de laboratorio
(1, 5, 1), -- Cateterismo cardiaco
-- Ingreso 2
(2, 6, 5), -- Servicio de hospitalizacion doble
(2, 7, 2), -- Radiografia de torax
(2, 8, 15), -- Antibiotico intravenoso (Ceftriaxona)
-- Ingreso 3
(3, 6, 1), -- Servicio de hospitalizacion doble
(3, 9, 4), -- Nebulizaciones
(3, 10, 1), -- Consulta pediatria
-- Ingreso 4
(4, 11, 1), -- Apendicectomia laparoscopica
(4, 12, 1), -- Anestesia general
(4, 2, 3), -- Servicio de hospitalizacion individual
-- Ingreso 5
(5, 3, 1), -- Consulta cardiologia
(5, 13, 1), -- Electrocardiograma
-- Ingreso 6
(6, 14, 1), -- Consulta urgencias
(6, 15, 2), -- Radiografia de tobillo
(6, 16, 1), -- Vendaje elastico
-- Ingreso 7
(7, 17, 1), -- Cirugia ortopedica (fijacion interna)
(7, 2, 5), -- Servicio de hospitalizacion individual
(7, 18, 1), -- Yeso / ferula
-- Ingreso 8
(8, 1, 1), -- Servicio de hospitalizacion terapia intensiva
(8, 19, 1), -- Ventilacion mecanica
(8, 20, 3), -- Gasometria arterial
-- Ingreso 9
(9, 3, 1), -- Consulta cardiologia
-- Ingreso 10
(10, 14, 1), -- Consulta urgencias
(10, 21, 1), -- Ultrasonido abdominal
(10, 22, 2); -- Solucion intravenosa Hartmann 1000 ml

COMMIT;

-- ---------- Verificacion rapida: conteo de filas por tabla ----------
SELECT 'departamentos' AS tabla, COUNT(*) AS filas FROM departamentos
UNION ALL SELECT 'habitaciones', COUNT(*) FROM habitaciones
UNION ALL SELECT 'empleados',    COUNT(*) FROM empleados
UNION ALL SELECT 'pacientes',    COUNT(*) FROM pacientes
UNION ALL SELECT 'direcciones',  COUNT(*) FROM direcciones
UNION ALL SELECT 'ingresos',     COUNT(*) FROM ingresos
UNION ALL SELECT 'ocupaciones',  COUNT(*) FROM ocupaciones
UNION ALL SELECT 'conceptos',    COUNT(*) FROM conceptos
UNION ALL SELECT 'cargos',       COUNT(*) FROM cargos;

-- ---------- Totales de cuenta (suma de cargos) ----------
SELECT * FROM vw_cuentas ORDER BY ingreso_id;

-- ---------- Catalogo y detalle de cargos para la interfaz ----------
SELECT concepto_id, concepto, unidad_medida, precio_unitario
FROM conceptos ORDER BY concepto_id;
SELECT * FROM vw_cargos_detalle ORDER BY cargo_id;
