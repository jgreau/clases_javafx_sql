-- =====================================================================
-- Academia de Música SonoRitmo - Base de datos (MySQL 8)
-- Crea la base de datos sonoritmo, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS sonoritmo;
CREATE DATABASE sonoritmo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE sonoritmo;

-- Catálogo de tipos de clase
CREATE TABLE tipo_clase (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_clase PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_clase_descripcion UNIQUE (descripcion)
);

-- Clases registradas.
-- instrumento, evaluacion_nivel y sala_privada se usan solo para clases individuales;
-- integrantes se usa solo para clases grupales.
CREATE TABLE clase_musical (
    id                INT          NOT NULL AUTO_INCREMENT,
    id_tipo           INT          NOT NULL,
    codigo_clase      VARCHAR(20)  NOT NULL,
    duracion_meses    INT          NOT NULL,
    cupo_maximo       INT          NOT NULL,
    instrumento       VARCHAR(50)  NULL,
    evaluacion_nivel  BOOLEAN      NULL,
    sala_privada      BOOLEAN      NULL,
    integrantes       INT          NULL,
    CONSTRAINT pk_clase_musical PRIMARY KEY (id),
    CONSTRAINT fk_clase_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_clase (id_tipo),
    CONSTRAINT uq_clase_codigo UNIQUE (codigo_clase),
    CONSTRAINT ck_clase_duracion CHECK (duracion_meses BETWEEN 1 AND 12),
    CONSTRAINT ck_clase_cupo CHECK (cupo_maximo > 0),
    CONSTRAINT ck_clase_integrantes CHECK (integrantes > 0)
);

-- Datos iniciales
INSERT INTO tipo_clase (id_tipo, descripcion) VALUES (1, 'Clase Individual');
INSERT INTO tipo_clase (id_tipo, descripcion) VALUES (2, 'Clase Grupal');
