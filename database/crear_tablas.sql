-- =============================================
-- Sistema de Pañol - Base de datos PostgreSQL
-- Proyecto JVIOFCYBSP - Task JVIOFCYBSP-12
-- =============================================

-- Tabla de herramientas y EPP del pañol
CREATE TABLE herramienta (
    codigo        VARCHAR(10)  PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    categoria     VARCHAR(30)  NOT NULL
                  CHECK (categoria IN ('Herramienta manual', 'Eléctrica', 'EPP', 'Medición')),
    estado        VARCHAR(20)  NOT NULL DEFAULT 'Disponible'
                  CHECK (estado IN ('Disponible', 'Prestada', 'En mantención', 'Dada de baja')),
    ubicacion     VARCHAR(30),
    fecha_ingreso DATE         NOT NULL DEFAULT CURRENT_DATE
);

-- Tabla de trabajadores de la faena
CREATE TABLE trabajador (
    rut     VARCHAR(12)  PRIMARY KEY,
    nombre  VARCHAR(100) NOT NULL,
    area    VARCHAR(50),
    turno   CHAR(1)      CHECK (turno IN ('A', 'B', 'C')),
    activo  BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Tabla de préstamos (une herramienta con trabajador)
CREATE TABLE prestamo (
    id                        SERIAL       PRIMARY KEY,
    codigo_herramienta        VARCHAR(10)  NOT NULL REFERENCES herramienta(codigo),
    rut_trabajador            VARCHAR(12)  NOT NULL REFERENCES trabajador(rut),
    fecha_salida              TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_devolucion_esperada DATE         NOT NULL,
    fecha_devolucion_real     TIMESTAMP,
    estado_devolucion         VARCHAR(20)
                              CHECK (estado_devolucion IN ('Buen estado', 'Dañada')),
    observaciones             TEXT
);

-- Una herramienta solo puede tener un préstamo activo (sin devolver) a la vez
CREATE UNIQUE INDEX un_prestamo_activo
    ON prestamo (codigo_herramienta)
    WHERE fecha_devolucion_real IS NULL;