-- =====================================================================
-- Gimnasio FitZona en 3FN (MySQL 8): una tabla común y una por subtipo.
-- OJO: si la base fitzona_3fn ya existe, la borra y la vuelve a crear.
-- No toca la base fitzona del ejemplo de una sola tabla.
-- =====================================================================

DROP DATABASE IF EXISTS fitzona_3fn;
CREATE DATABASE fitzona_3fn CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE fitzona_3fn;

CREATE TABLE tipo_plan (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_plan PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_plan_descripcion UNIQUE (descripcion)
);

-- Datos comunes a todos los planes
CREATE TABLE plan_gimnasio (
    id                  INT          NOT NULL AUTO_INCREMENT,
    id_tipo             INT          NOT NULL,
    codigo_plan         VARCHAR(20)  NOT NULL,
    duracion_meses      INT          NOT NULL,
    sesiones_mensuales  INT          NOT NULL,
    CONSTRAINT pk_plan_gimnasio PRIMARY KEY (id),
    CONSTRAINT fk_plan_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_plan (id_tipo),
    CONSTRAINT uq_plan_codigo UNIQUE (codigo_plan),
    CONSTRAINT ck_plan_duracion CHECK (duracion_meses BETWEEN 1 AND 24),
    CONSTRAINT ck_plan_sesiones CHECK (sesiones_mensuales > 0)
);

-- Datos propios de cada subtipo: la PK es también FK hacia plan_gimnasio
CREATE TABLE plan_personal (
    plan_id            INT          NOT NULL,
    entrenador         VARCHAR(50)  NOT NULL,
    evaluacion_fisica  BOOLEAN      NOT NULL,
    casillero          BOOLEAN      NOT NULL,
    CONSTRAINT pk_plan_personal PRIMARY KEY (plan_id),
    CONSTRAINT fk_personal_plan FOREIGN KEY (plan_id)
        REFERENCES plan_gimnasio (id) ON DELETE CASCADE
);

CREATE TABLE plan_grupal (
    plan_id           INT  NOT NULL,
    clases_semanales  INT  NOT NULL,
    CONSTRAINT pk_plan_grupal PRIMARY KEY (plan_id),
    CONSTRAINT fk_grupal_plan FOREIGN KEY (plan_id)
        REFERENCES plan_gimnasio (id) ON DELETE CASCADE,
    CONSTRAINT ck_grupal_clases CHECK (clases_semanales > 0)
);

INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (1, 'Plan Personal');
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES (2, 'Plan Grupal');
