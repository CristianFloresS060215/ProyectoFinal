-- =====================================================================
-- PROCEDIMIENTOS ALMACENADOS DE INSERCIÓN (CallableStatement)
-- =====================================================================

-- 1. Insertar Ingreso (y ocupación opcional si no es ambulatorio)
CREATE OR REPLACE PROCEDURE sp_registrar_ingreso(
    IN  p_paciente_id     INTEGER,
    IN  p_empleado_id     INTEGER,
    IN  p_condicion       VARCHAR(100),
    IN  p_ambulatorio     BOOLEAN,
    IN  p_peso            NUMERIC(5,2),
    IN  p_altura          NUMERIC(3,2),
    IN  p_descripcion     VARCHAR(100),
    IN  p_estado_cuenta   VARCHAR(20),
    IN  p_num_habitacion  VARCHAR(10),
    OUT p_nuevo_ingreso_id INTEGER
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_ahora         TIMESTAMP := CURRENT_TIMESTAMP;
    v_fecha_emision TIMESTAMP;
    v_departamento  VARCHAR(50) := 'Urgencias';
BEGIN
    IF p_estado_cuenta = 'Pendiente' THEN
        v_fecha_emision := v_ahora;
    ELSE
        v_fecha_emision := NULL;
    END IF;

    IF p_empleado_id IS NOT NULL THEN
        SELECT nombre_departamento
          INTO v_departamento
          FROM empleados
         WHERE empleado_id = p_empleado_id;

        IF v_departamento IS NULL THEN
            v_departamento := 'Urgencias';
        END IF;
    END IF;

    INSERT INTO ingresos (
        paciente_id, nombre_departamento, empleado_id, condicion,
        fecha_admision, fecha_alta, ambulatorio, peso, altura,
        estado_ingreso, descripcion, estado_cuenta, fecha_emision, fecha_pago
    ) VALUES (
        p_paciente_id, v_departamento, p_empleado_id, p_condicion,
        v_ahora, NULL, p_ambulatorio, p_peso, p_altura,
        'Activo', p_descripcion, p_estado_cuenta, v_fecha_emision, NULL
    )
    RETURNING ingreso_id INTO p_nuevo_ingreso_id;

    IF NOT p_ambulatorio AND p_num_habitacion IS NOT NULL AND btrim(p_num_habitacion) <> '' THEN
        INSERT INTO ocupaciones (ingreso_id, num_habitacion, fecha_entrada, fecha_salida)
        VALUES (p_nuevo_ingreso_id, btrim(p_num_habitacion), v_ahora, NULL);
    END IF;
END;
$$;

-- 2. Insertar Cargo (actualiza cuenta a Pendiente si estaba Sin cuenta; trigger asigna precio y unidad)
CREATE OR REPLACE PROCEDURE sp_agregar_cargo(
    IN p_ingreso_id  INTEGER,
    IN p_concepto_id INTEGER,
    IN p_cantidad    NUMERIC(10,2)
)
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE ingresos
       SET estado_cuenta = 'Pendiente',
           fecha_emision = COALESCE(fecha_emision, CURRENT_TIMESTAMP)
     WHERE ingreso_id = p_ingreso_id
       AND estado_cuenta = 'Sin cuenta';

    INSERT INTO cargos (ingreso_id, concepto_id, cantidad)
    VALUES (p_ingreso_id, p_concepto_id, p_cantidad);
END;
$$;

-- 3. Insertar Paciente (y dirección vigente opcional si se envía calle)
CREATE OR REPLACE PROCEDURE sp_registrar_paciente(
    IN  p_nombre           VARCHAR(50),
    IN  p_apellidos        VARCHAR(50),
    IN  p_genero           VARCHAR(20),
    IN  p_fecha_nacimiento DATE,
    IN  p_nss              VARCHAR(11),
    IN  p_tel_celular      VARCHAR(20),
    IN  p_nombre_contacto  VARCHAR(100),
    IN  p_telefono_contacto VARCHAR(20),
    IN  p_calle            VARCHAR(150),
    IN  p_ciudad           VARCHAR(100),
    IN  p_cp               VARCHAR(10),
    OUT p_nuevo_paciente_id INTEGER
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO pacientes (
        nombre, apellidos, genero, fecha_nacimiento, nss,
        tel_celular, nombre_contacto, telefono_contacto
    ) VALUES (
        p_nombre, p_apellidos, p_genero, p_fecha_nacimiento, p_nss,
        p_tel_celular, p_nombre_contacto, p_telefono_contacto
    )
    RETURNING paciente_id INTO p_nuevo_paciente_id;

    IF p_calle IS NOT NULL AND btrim(p_calle) <> '' THEN
        INSERT INTO direcciones (
            empleado_id, paciente_id, numero_calle_colonia,
            ciudad_estado, codigo_postal, fecha_inicio, fecha_fin
        ) VALUES (
            NULL,
            p_nuevo_paciente_id,
            btrim(p_calle),
            CASE
                WHEN p_ciudad IS NULL OR btrim(p_ciudad) = '' THEN 'Sin especificar'
                ELSE btrim(p_ciudad)
            END,
            btrim(p_cp),
            CURRENT_DATE,
            NULL
        );
    END IF;
END;
$$;