-- =====================================================================
-- Taller de Arte Kizazo - Script de base de datos (Oracle 19c o superior)
-- Ejecutar completo en SQL Developer con F5 (Ejecutar script).
-- =====================================================================

-- ---------------------------------------------------------------------
-- Borrado de tablas (orden inverso de dependencias). Ignora el error
-- ORA-00942 (la tabla no existe) para poder ejecutar el script varias veces.
-- ---------------------------------------------------------------------
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE reserva CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE clase CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE alumno CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE profesor CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE estado_reserva CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE tipo_clase CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

-- ---------------------------------------------------------------------
-- Catálogos
-- ---------------------------------------------------------------------
CREATE TABLE tipo_clase (
    id_tipo     NUMBER(2)    CONSTRAINT pk_tipo_clase PRIMARY KEY,
    descripcion VARCHAR2(30) NOT NULL CONSTRAINT uq_tipo_clase_desc UNIQUE
);

CREATE TABLE estado_reserva (
    codigo      VARCHAR2(30) CONSTRAINT pk_estado_reserva PRIMARY KEY,
    descripcion VARCHAR2(40) NOT NULL,
    orden       NUMBER(1)    NOT NULL CONSTRAINT uq_estado_reserva_orden UNIQUE
);

-- ---------------------------------------------------------------------
-- Personas
-- ---------------------------------------------------------------------
CREATE TABLE profesor (
    rut             VARCHAR2(10) CONSTRAINT pk_profesor PRIMARY KEY,
    nombre_completo VARCHAR2(80) NOT NULL
);

CREATE TABLE alumno (
    rut             VARCHAR2(10) CONSTRAINT pk_alumno PRIMARY KEY,
    nombre_completo VARCHAR2(80) NOT NULL,
    telefono        CHAR(9)      NOT NULL
        CONSTRAINT ck_alumno_telefono CHECK (REGEXP_LIKE(telefono, '^9[0-9]{8}$'))
);

-- ---------------------------------------------------------------------
-- Clase: una sola tabla para toda la jerarquía (Animación, Pintura, Dibujo).
-- Las columnas propias de cada tipo aceptan null.
-- ---------------------------------------------------------------------
CREATE TABLE clase (
    id_clase              VARCHAR2(6)  CONSTRAINT pk_clase PRIMARY KEY
        CONSTRAINT ck_clase_id CHECK (REGEXP_LIKE(id_clase, '^[A-Z]{4}[0-9]{2}$')),
    id_tipo               NUMBER(2)    NOT NULL
        CONSTRAINT fk_clase_tipo REFERENCES tipo_clase (id_tipo),
    nombre                VARCHAR2(60) NOT NULL,
    duracion_horas        NUMBER(1)    DEFAULT 2 NOT NULL
        CONSTRAINT ck_clase_duracion CHECK (duracion_horas = 2),
    cantidad_clases       NUMBER(1)    NOT NULL
        CONSTRAINT ck_clase_cantidad CHECK (cantidad_clases BETWEEN 1 AND 6),
    rut_profesor          VARCHAR2(10) NOT NULL
        CONSTRAINT fk_clase_profesor REFERENCES profesor (rut),
    tiene_experiencia     NUMBER(1)    DEFAULT 0 NOT NULL
        CONSTRAINT ck_clase_experiencia CHECK (tiene_experiencia IN (0, 1)),
    fecha                 DATE         NOT NULL,
    bloque_horario        VARCHAR2(5)  NOT NULL
        CONSTRAINT ck_clase_bloque CHECK (bloque_horario IN ('B1', 'B2', 'B3', 'B4', 'B5')),
    -- Animación
    tiene_licencia_propia NUMBER(1)
        CONSTRAINT ck_clase_licencia CHECK (tiene_licencia_propia IN (0, 1)),
    es_personalizada      NUMBER(1)
        CONSTRAINT ck_clase_personalizada CHECK (es_personalizada IN (0, 1)),
    tiene_equipo          NUMBER(1)    -- Animación y Dibujo
        CONSTRAINT ck_clase_equipo CHECK (tiene_equipo IN (0, 1)),
    -- Pintura
    tipo_pintura          VARCHAR2(10)
        CONSTRAINT ck_clase_tipo_pintura CHECK (tipo_pintura IN ('ACRILICO', 'OLEO', 'ACUARELA')),
    soporte               VARCHAR2(10)
        CONSTRAINT ck_clase_soporte CHECK (soporte IN ('PAPEL', 'LIENZO')),
    tiene_material        NUMBER(1)
        CONSTRAINT ck_clase_material CHECK (tiene_material IN (0, 1)),
    -- Dibujo
    modalidad             VARCHAR2(12)
        CONSTRAINT ck_clase_modalidad CHECK (modalidad IN ('TRADICIONAL', 'DIGITAL')),
    -- Un profesor no puede tener dos clases en la misma fecha y bloque
    CONSTRAINT uq_clase_profesor_horario UNIQUE (rut_profesor, fecha, bloque_horario)
);

-- ---------------------------------------------------------------------
-- Reserva: relación N:M entre alumno y clase
-- ---------------------------------------------------------------------
CREATE TABLE reserva (
    id             NUMBER(10) GENERATED BY DEFAULT ON NULL AS IDENTITY
        CONSTRAINT pk_reserva PRIMARY KEY,
    rut_alumno     VARCHAR2(10) NOT NULL
        CONSTRAINT fk_reserva_alumno REFERENCES alumno (rut),
    id_clase       VARCHAR2(6)  NOT NULL
        CONSTRAINT fk_reserva_clase REFERENCES clase (id_clase),
    estado         VARCHAR2(30) NOT NULL
        CONSTRAINT fk_reserva_estado REFERENCES estado_reserva (codigo),
    fecha_registro DATE DEFAULT SYSDATE NOT NULL,
    CONSTRAINT uq_reserva_alumno_clase UNIQUE (rut_alumno, id_clase)
);

-- ---------------------------------------------------------------------
-- Datos iniciales
-- ---------------------------------------------------------------------
INSERT INTO tipo_clase (id_tipo, descripcion) VALUES (1, 'Animación');
INSERT INTO tipo_clase (id_tipo, descripcion) VALUES (2, 'Pintura');
INSERT INTO tipo_clase (id_tipo, descripcion) VALUES (3, 'Dibujo');

INSERT INTO estado_reserva (codigo, descripcion, orden) VALUES ('RESERVADA_PAGADA', 'Reservada y pagada', 1);
INSERT INTO estado_reserva (codigo, descripcion, orden) VALUES ('RESERVADA_SIN_PAGAR', 'Reservada sin pagar', 2);
INSERT INTO estado_reserva (codigo, descripcion, orden) VALUES ('IMPARTIDA', 'Impartida', 3);
INSERT INTO estado_reserva (codigo, descripcion, orden) VALUES ('CANCELADA_REPROGRAMADA', 'Cancelada / reprogramada', 4);

-- Profesores fijos del taller (no se administran desde la aplicación)
INSERT INTO profesor (rut, nombre_completo) VALUES ('12345678-5', 'Daniela Ortega');
INSERT INTO profesor (rut, nombre_completo) VALUES ('11111111-1', 'Federico Furrencio');

INSERT INTO alumno (rut, nombre_completo, telefono) VALUES ('22222222-2', 'Valentina Muñoz Pérez', '912345678');
INSERT INTO alumno (rut, nombre_completo, telefono) VALUES ('15555555-6', 'Benjamín Díaz Contreras', '987654321');

COMMIT;
