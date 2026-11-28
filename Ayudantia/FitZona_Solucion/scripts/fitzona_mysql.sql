-- =====================================================================
-- Gimnasio FitZona - Base de datos (MySQL 8)
-- Crea la base de datos fitzona, sus tablas y los datos iniciales.
-- OJO: si la base fitzona ya existe, la borra y la vuelve a crear.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS fitzona;
CREATE DATABASE fitzona CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE fitzona;

-- Catálogo de tipos de plan
CREATE TABLE tipo_plan (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_plan PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_plan_descripcion UNIQUE (descripcion)
);

-- Planes registrados.
-- entrenador, evaluacion_fisica y casillero se usan solo para planes personales;
-- clases_semanales se usa solo para planes grupales.
CREATE TABLE plan_gimnasio (
    id                  INT          NOT NULL AUTO_INCREMENT,
    id_tipo             INT          NOT NULL,
    codigo_plan         VARCHAR(20)  NOT NULL,
    duracion_meses      INT          NOT NULL,
    sesiones_mensuales  INT          NOT NULL,
    entrenador          VARCHAR(50)  NULL,
    evaluacion_fisica   BOOLEAN      NULL,
    casillero           BOOLEAN      NULL,
    clases_semanales    INT          NULL,
    CONSTRAINT pk_plan_gimnasio PRIMARY KEY (id),
    CONSTRAINT fk_plan_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_plan (id_tipo),
    CONSTRAINT uq_plan_codigo UNIQUE (codigo_plan),
    CONSTRAINT ck_plan_duracion CHECK (duracion_meses BETWEEN 1 AND 24),
    CONSTRAINT ck_plan_sesiones CHECK (sesiones_mensuales > 0),
    CONSTRAINT ck_plan_clases CHECK (clases_semanales > 0)
);

-- Datos iniciales
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (1, 'Plan Personal');
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (2, 'Plan Grupal');
