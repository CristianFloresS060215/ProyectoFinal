-- =====================================================================
--  PROYECTO FINAL - PARTE 2: IMPLEMENTACION DE LA BASE DE DATOS
--  Script 1: Creacion de la base de datos y sus tablas (PostgreSQL)
--  Base de datos de admisiones hospitalarias - Equipo 2
--
--  Ejecucion (psql):   psql -U postgres -f 01_crear_base_datos.sql
--  Requiere PostgreSQL 12+ (columnas generadas) y la extension btree_gist
--  (viene incluida en el instalador oficial).
-- =====================================================================

-- ---------------------------------------------------------------------
-- 0. Base de datos (CREATE DATABASE no corre dentro de una transaccion)
-- ---------------------------------------------------------------------
-- ADVERTENCIA: elimina la base anterior y todos sus datos. Hacer respaldo antes.
DROP DATABASE IF EXISTS hospital_db;
CREATE DATABASE hospital_db
    ENCODING 'UTF8'
    TEMPLATE template0;

\connect hospital_db

-- Necesaria para impedir periodos de domicilio superpuestos
CREATE EXTENSION IF NOT EXISTS btree_gist;

-- =====================================================================
-- 1. TABLAS INDEPENDIENTES
-- =====================================================================

-- ---------- Conceptos (catalogo de servicios, insumos y precios vigentes) ----------
CREATE TABLE conceptos (
    concepto_id     INTEGER GENERATED ALWAYS AS IDENTITY,
    concepto        VARCHAR(100)   NOT NULL,
    unidad_medida   VARCHAR(30)    NOT NULL DEFAULT 'Pieza',
    precio_unitario NUMERIC(10,2)  NOT NULL,
    CONSTRAINT pk_conceptos PRIMARY KEY (concepto_id),
    CONSTRAINT uq_conceptos_concepto UNIQUE (concepto),
    CONSTRAINT ck_conceptos_precio CHECK (precio_unitario >= 0)
);

-- ---------- Departamentos (catalogo; nombre unico) ----------
CREATE TABLE departamentos (
    departamento_id      INTEGER GENERATED ALWAYS AS IDENTITY,
    nombre_departamento  VARCHAR(50)  NOT NULL,
    descripcion          VARCHAR(200),
    CONSTRAINT pk_departamentos PRIMARY KEY (departamento_id),
    CONSTRAINT uq_departamentos_nombre UNIQUE (nombre_departamento)
);

-- ---------- Habitaciones ----------
-- La disponibilidad de camas se calcula con la tabla ocupaciones.
CREATE TABLE habitaciones (
    num_habitacion     VARCHAR(10)  NOT NULL,
    capacidad          SMALLINT     NOT NULL DEFAULT 1,
    estado_habitacion  VARCHAR(30)  NOT NULL DEFAULT 'Disponible',
    CONSTRAINT pk_habitaciones PRIMARY KEY (num_habitacion),
    CONSTRAINT ck_habitaciones_num CHECK (num_habitacion ~ '^[0-9]{3,4}$'),
    CONSTRAINT ck_habitaciones_capacidad CHECK (capacidad > 0),
    CONSTRAINT ck_habitaciones_estado CHECK (estado_habitacion IN
        ('Disponible', 'Mantenimiento', 'Fuera de servicio'))
);

-- ---------- Pacientes ----------
CREATE TABLE pacientes (
    paciente_id        INTEGER GENERATED ALWAYS AS IDENTITY,
    nombre             VARCHAR(50)  NOT NULL,
    apellidos          VARCHAR(50),
    genero             VARCHAR(20)  NOT NULL,
    fecha_nacimiento   DATE         NOT NULL,
    nss                VARCHAR(11),
    tel_celular        VARCHAR(20),
    tel_trabajo        VARCHAR(20),
    nombre_contacto    VARCHAR(100),
    telefono_contacto  VARCHAR(20),
    CONSTRAINT pk_pacientes PRIMARY KEY (paciente_id),
    CONSTRAINT uq_pacientes_nss UNIQUE (nss),
    CONSTRAINT ck_pacientes_genero CHECK (genero IN
        ('Masculino', 'Femenino', 'Otro', 'No especificado')),
    CONSTRAINT ck_pacientes_nss CHECK (nss IS NULL OR nss ~ '^[0-9]{11}$'),
    CONSTRAINT ck_pacientes_fecha_nac CHECK
        (fecha_nacimiento BETWEEN DATE '1900-01-01' AND CURRENT_DATE),
    CONSTRAINT ck_pacientes_tel_celular CHECK
        (tel_celular IS NULL OR tel_celular ~ '^[0-9+() -]{7,20}$'),
    CONSTRAINT ck_pacientes_tel_trabajo CHECK
        (tel_trabajo IS NULL OR tel_trabajo ~ '^[0-9+() -]{7,20}$'),
    CONSTRAINT ck_pacientes_tel_contacto CHECK
        (telefono_contacto IS NULL OR telefono_contacto ~ '^[0-9+() -]{7,20}$')
);

-- =====================================================================
-- 2. TABLAS DEPENDIENTES (nivel 1)
-- =====================================================================

-- ---------- Empleados ----------
CREATE TABLE empleados (
    empleado_id          INTEGER GENERATED ALWAYS AS IDENTITY,
    nombre               VARCHAR(50)  NOT NULL,
    apellidos            VARCHAR(50)  NOT NULL,
    genero               VARCHAR(20)  NOT NULL,
    nombre_departamento  VARCHAR(50)  NOT NULL,
    fecha_nacimiento     DATE         NOT NULL,
    cualificaciones      VARCHAR(200) NOT NULL,
    titulo_trabajo       VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_empleados PRIMARY KEY (empleado_id),
    CONSTRAINT fk_empleados_departamento FOREIGN KEY (nombre_departamento)
        REFERENCES departamentos (nombre_departamento)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_empleados_genero CHECK (genero IN
        ('Masculino', 'Femenino', 'Otro', 'No especificado')),
    CONSTRAINT ck_empleados_fecha_nac CHECK
        (fecha_nacimiento BETWEEN DATE '1900-01-01' AND CURRENT_DATE)
);

-- ---------- Direcciones (empleados y pacientes, con historial) ----------
-- Cada registro pertenece a un empleado O a un paciente, nunca a ambos.
-- Maximo una direccion vigente (fecha_fin NULL) y sin periodos superpuestos.
CREATE TABLE direcciones (
    direccion_id         INTEGER GENERATED ALWAYS AS IDENTITY,
    empleado_id          INTEGER,
    paciente_id          INTEGER,
    numero_calle_colonia VARCHAR(150) NOT NULL,
    ciudad_estado        VARCHAR(100) NOT NULL,
    codigo_postal        VARCHAR(10)  NOT NULL,
    fecha_inicio         DATE         NOT NULL DEFAULT CURRENT_DATE,
    fecha_fin            DATE,
    CONSTRAINT pk_direcciones PRIMARY KEY (direccion_id),
    CONSTRAINT fk_direcciones_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleados (empleado_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_direcciones_paciente FOREIGN KEY (paciente_id)
        REFERENCES pacientes (paciente_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_direcciones_duenio CHECK (num_nonnulls(empleado_id, paciente_id) = 1),
    CONSTRAINT ck_direcciones_cp CHECK (codigo_postal ~ '^[0-9]{5}$'),
    CONSTRAINT ck_direcciones_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
    -- Periodos historicos que no pueden superponerse (por persona)
    CONSTRAINT ex_direcciones_empleado_periodos EXCLUDE USING gist
        (empleado_id WITH =, daterange(fecha_inicio, fecha_fin, '[]') WITH &&)
        WHERE (empleado_id IS NOT NULL),
    CONSTRAINT ex_direcciones_paciente_periodos EXCLUDE USING gist
        (paciente_id WITH =, daterange(fecha_inicio, fecha_fin, '[]') WITH &&)
        WHERE (paciente_id IS NOT NULL)
);

-- Solo una direccion vigente por persona
CREATE UNIQUE INDEX uq_direcciones_empleado_vigente ON direcciones (empleado_id)
    WHERE fecha_fin IS NULL AND empleado_id IS NOT NULL;
CREATE UNIQUE INDEX uq_direcciones_paciente_vigente ON direcciones (paciente_id)
    WHERE fecha_fin IS NULL AND paciente_id IS NOT NULL;

-- =====================================================================
-- 3. INGRESOS (episodio de atencion + datos de su cuenta)
-- =====================================================================
-- El total de la cuenta NO se guarda: es la suma de cargos.total_articulo
-- (ver vista vw_cuentas). Una cuenta se paga en una sola exhibicion.
CREATE TABLE ingresos (
    ingreso_id           INTEGER GENERATED ALWAYS AS IDENTITY,
    paciente_id          INTEGER       NOT NULL,
    nombre_departamento  VARCHAR(50)   NOT NULL,
    empleado_id          INTEGER,
    condicion            VARCHAR(100)  NOT NULL,
    fecha_admision       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_alta           TIMESTAMP,
    ambulatorio          BOOLEAN       NOT NULL DEFAULT FALSE,
    peso                 NUMERIC(5,2),
    altura               NUMERIC(3,2),
    estado_ingreso       VARCHAR(20)   NOT NULL DEFAULT 'Activo',
    descripcion          VARCHAR(100)  NOT NULL,
    estado_cuenta        VARCHAR(20)   NOT NULL DEFAULT 'Sin cuenta',
    fecha_emision        TIMESTAMP,
    fecha_pago           TIMESTAMP,
    CONSTRAINT pk_ingresos PRIMARY KEY (ingreso_id),
    CONSTRAINT fk_ingresos_paciente FOREIGN KEY (paciente_id)
        REFERENCES pacientes (paciente_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_ingresos_departamento FOREIGN KEY (nombre_departamento)
        REFERENCES departamentos (nombre_departamento)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_ingresos_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleados (empleado_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_ingresos_peso CHECK (peso IS NULL OR (peso > 0 AND peso <= 500)),
    CONSTRAINT ck_ingresos_altura CHECK (altura IS NULL OR (altura > 0 AND altura <= 2.80)),
    CONSTRAINT ck_ingresos_estado CHECK (estado_ingreso IN
        ('Activo', 'Finalizado', 'Cancelado')),
    CONSTRAINT ck_ingresos_fecha_alta CHECK
        (fecha_alta IS NULL OR fecha_alta >= fecha_admision),
    -- Activo = sin alta; Finalizado = con alta
    CONSTRAINT ck_ingresos_estado_alta CHECK (
        (estado_ingreso = 'Activo'     AND fecha_alta IS NULL) OR
        (estado_ingreso = 'Finalizado' AND fecha_alta IS NOT NULL) OR
         estado_ingreso = 'Cancelado'),
    -- Cuenta
    CONSTRAINT ck_ingresos_estado_cuenta CHECK (estado_cuenta IN
        ('Sin cuenta', 'Pendiente', 'Pagada', 'Cancelada')),
    CONSTRAINT ck_ingresos_cuenta_coherente CHECK (
        (estado_cuenta = 'Sin cuenta' AND fecha_emision IS NULL AND fecha_pago IS NULL) OR
        (estado_cuenta IN ('Pendiente', 'Cancelada')
                                      AND fecha_emision IS NOT NULL AND fecha_pago IS NULL) OR
        (estado_cuenta = 'Pagada'     AND fecha_emision IS NOT NULL AND fecha_pago IS NOT NULL)),
    CONSTRAINT ck_ingresos_fecha_emision CHECK
        (fecha_emision IS NULL OR fecha_emision >= fecha_admision),
    CONSTRAINT ck_ingresos_fecha_pago CHECK
        (fecha_pago IS NULL OR fecha_pago >= fecha_emision)
);

-- ---------- Cargos (renglones de la cuenta de cada ingreso) ----------
-- Java solo envia ingreso_id, concepto_id y cantidad.
-- El trigger copia la unidad y el precio vigente al registrar el cargo.
-- Se conservan como datos historicos: modificar el catalogo no altera cuentas previas.
CREATE TABLE cargos (
    cargo_id         INTEGER GENERATED ALWAYS AS IDENTITY,
    ingreso_id       INTEGER        NOT NULL,
    concepto_id      INTEGER        NOT NULL,
    cantidad         NUMERIC(10,2)  NOT NULL DEFAULT 1,
    unidad_medida    VARCHAR(30)    NOT NULL,
    precio_unitario  NUMERIC(10,2)  NOT NULL,
    total_articulo   NUMERIC(12,2)  GENERATED ALWAYS AS (cantidad * precio_unitario) STORED,
    CONSTRAINT pk_cargos PRIMARY KEY (cargo_id),
    CONSTRAINT fk_cargos_ingreso FOREIGN KEY (ingreso_id)
        REFERENCES ingresos (ingreso_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_cargos_concepto FOREIGN KEY (concepto_id)
        REFERENCES conceptos (concepto_id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT ck_cargos_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_cargos_precio CHECK (precio_unitario >= 0)
);

-- Asigna el precio del catalogo, sin depender de calculos en Java.
CREATE OR REPLACE FUNCTION fn_asignar_precio_cargo() RETURNS trigger AS $$
BEGIN
    IF TG_OP = 'UPDATE' THEN
        IF NEW.concepto_id IS NOT DISTINCT FROM OLD.concepto_id THEN
            -- Cambiar la cantidad no debe cambiar el precio historico.
            -- Tampoco se permite modificar manualmente el precio o unidad del cargo.
            NEW.precio_unitario := OLD.precio_unitario;
            NEW.unidad_medida := OLD.unidad_medida;
            RETURN NEW;
        END IF;
    END IF;

    SELECT c.precio_unitario, c.unidad_medida
      INTO NEW.precio_unitario, NEW.unidad_medida
      FROM conceptos c
     WHERE c.concepto_id = NEW.concepto_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El concepto % no existe en el catalogo', NEW.concepto_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_asignar_precio_cargo
    BEFORE INSERT OR UPDATE OF concepto_id, precio_unitario, unidad_medida
    ON cargos
    FOR EACH ROW EXECUTE FUNCTION fn_asignar_precio_cargo();

-- ---------- Ocupaciones (historial de estancias en habitaciones) ----------
CREATE TABLE ocupaciones (
    ocupacion_id    INTEGER GENERATED ALWAYS AS IDENTITY,
    ingreso_id      INTEGER      NOT NULL,
    num_habitacion  VARCHAR(10)  NOT NULL,
    fecha_entrada   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_salida    TIMESTAMP,
    CONSTRAINT pk_ocupaciones PRIMARY KEY (ocupacion_id),
    CONSTRAINT fk_ocupaciones_ingreso FOREIGN KEY (ingreso_id)
        REFERENCES ingresos (ingreso_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ocupaciones_habitacion FOREIGN KEY (num_habitacion)
        REFERENCES habitaciones (num_habitacion)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_ocupaciones_fechas CHECK
        (fecha_salida IS NULL OR fecha_salida >= fecha_entrada)
);

-- =====================================================================
-- 4. LOGICA DE VALIDACION: ocupacion de habitaciones
--    - la habitacion debe estar 'Disponible'
--    - el ingreso no puede ser ambulatorio
--    - un ingreso no puede estar en dos habitaciones a la vez
--    - no se puede superar la capacidad de la habitacion en ningun momento
-- =====================================================================
CREATE OR REPLACE FUNCTION fn_validar_ocupacion() RETURNS trigger AS $$
DECLARE
    v_capacidad  SMALLINT;
    v_estado     VARCHAR(30);
    v_ambulat    BOOLEAN;
    v_max_ocupa  INTEGER;
BEGIN
    -- Bloquea la fila de la habitacion para serializar asignaciones concurrentes
    SELECT capacidad, estado_habitacion INTO v_capacidad, v_estado
    FROM habitaciones WHERE num_habitacion = NEW.num_habitacion FOR UPDATE;

    IF v_estado <> 'Disponible' THEN
        RAISE EXCEPTION 'La habitacion % no esta disponible (estado: %)',
            NEW.num_habitacion, v_estado;
    END IF;

    SELECT ambulatorio INTO v_ambulat FROM ingresos WHERE ingreso_id = NEW.ingreso_id;
    IF v_ambulat THEN
        RAISE EXCEPTION 'El ingreso % es ambulatorio y no puede ocupar habitacion',
            NEW.ingreso_id;
    END IF;

    IF EXISTS (SELECT 1 FROM ocupaciones o
               WHERE o.ingreso_id = NEW.ingreso_id
                 AND o.ocupacion_id IS DISTINCT FROM NEW.ocupacion_id
                 AND tsrange(o.fecha_entrada, o.fecha_salida, '[)')
                     && tsrange(NEW.fecha_entrada, NEW.fecha_salida, '[)')) THEN
        RAISE EXCEPTION 'El ingreso % ya tiene otra habitacion en ese periodo',
            NEW.ingreso_id;
    END IF;

    -- Maxima ocupacion simultanea dentro del periodo solicitado
    SELECT COALESCE(MAX(x.ocupantes), 0) INTO v_max_ocupa
    FROM (
        SELECT (SELECT COUNT(*) FROM ocupaciones o2
                WHERE o2.num_habitacion = NEW.num_habitacion
                  AND o2.ocupacion_id IS DISTINCT FROM NEW.ocupacion_id
                  AND o2.fecha_entrada <= t.instante
                  AND (o2.fecha_salida IS NULL OR o2.fecha_salida > t.instante)) AS ocupantes
        FROM (
            SELECT NEW.fecha_entrada AS instante
            UNION
            SELECT o.fecha_entrada
            FROM ocupaciones o
            WHERE o.num_habitacion = NEW.num_habitacion
              AND o.ocupacion_id IS DISTINCT FROM NEW.ocupacion_id
              AND o.fecha_entrada > NEW.fecha_entrada
              AND (NEW.fecha_salida IS NULL OR o.fecha_entrada < NEW.fecha_salida)
        ) t
    ) x;

    IF v_max_ocupa + 1 > v_capacidad THEN
        RAISE EXCEPTION 'La habitacion % excede su capacidad (%) en ese periodo',
            NEW.num_habitacion, v_capacidad;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_validar_ocupacion
    BEFORE INSERT OR UPDATE OF ingreso_id, num_habitacion, fecha_entrada, fecha_salida
    ON ocupaciones
    FOR EACH ROW EXECUTE FUNCTION fn_validar_ocupacion();

-- =====================================================================
-- 5. VISTAS: detalle de cargos y total de cada cuenta
-- =====================================================================
-- Detalle para mostrar en la interfaz, con el nombre del concepto.
CREATE VIEW vw_cargos_detalle AS
SELECT c.cargo_id,
       c.ingreso_id,
       c.concepto_id,
       co.concepto,
       c.cantidad,
       c.unidad_medida,
       c.precio_unitario,
       c.total_articulo
FROM cargos c
JOIN conceptos co ON co.concepto_id = c.concepto_id;

CREATE VIEW vw_cuentas AS
SELECT i.ingreso_id,
       i.paciente_id,
       i.estado_cuenta,
       i.fecha_emision,
       i.fecha_pago,
       COALESCE(SUM(c.total_articulo), 0) AS total
FROM   ingresos i
LEFT JOIN cargos c ON c.ingreso_id = i.ingreso_id
WHERE  i.estado_cuenta <> 'Sin cuenta'
GROUP BY i.ingreso_id;

-- =====================================================================
-- 6. INDICES sobre claves foraneas y busquedas frecuentes
-- =====================================================================
CREATE INDEX idx_empleados_departamento  ON empleados (nombre_departamento);
CREATE INDEX idx_direcciones_empleado    ON direcciones (empleado_id);
CREATE INDEX idx_direcciones_paciente    ON direcciones (paciente_id);
CREATE INDEX idx_ingresos_paciente       ON ingresos (paciente_id);
CREATE INDEX idx_ingresos_departamento   ON ingresos (nombre_departamento);
CREATE INDEX idx_ingresos_empleado       ON ingresos (empleado_id);
CREATE INDEX idx_cargos_ingreso          ON cargos (ingreso_id);
CREATE INDEX idx_cargos_concepto         ON cargos (concepto_id);
CREATE INDEX idx_ocupaciones_ingreso     ON ocupaciones (ingreso_id);
CREATE INDEX idx_ocupaciones_habitacion  ON ocupaciones (num_habitacion);
CREATE INDEX idx_pacientes_apellidos     ON pacientes (apellidos);

-- Fin del script 1
