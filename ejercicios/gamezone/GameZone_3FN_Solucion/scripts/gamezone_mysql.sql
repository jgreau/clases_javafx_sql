-- =====================================================================
-- Tienda GameZone - Base de datos en 3FN (MySQL 8)
-- Crea la base de datos gamezone_3fn, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS gamezone_3fn;
CREATE DATABASE gamezone_3fn CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE gamezone_3fn;

-- Catálogo de tipos de videojuego
CREATE TABLE tipo_videojuego (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_videojuego PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_videojuego_descripcion UNIQUE (descripcion)
);

-- Datos comunes a todos los videojuegos
CREATE TABLE videojuego (
    id                INT           NOT NULL AUTO_INCREMENT,
    id_tipo           INT           NOT NULL,
    titulo            VARCHAR(150)  NOT NULL,
    anio_lanzamiento  INT           NOT NULL,
    tamanio_gb        DECIMAL(6,2)  NOT NULL,
    CONSTRAINT pk_videojuego PRIMARY KEY (id),
    CONSTRAINT fk_videojuego_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_videojuego (id_tipo),
    CONSTRAINT ck_videojuego_anio CHECK (anio_lanzamiento BETWEEN 1990 AND 2026),
    CONSTRAINT ck_videojuego_tamanio CHECK (tamanio_gb > 0)
);

-- Datos propios de los juegos digitales
CREATE TABLE juego_digital (
    videojuego_id      INT          NOT NULL,
    plataforma         VARCHAR(60)  NOT NULL,
    parche_dia_uno     BOOLEAN      NOT NULL,
    acceso_anticipado  BOOLEAN      NOT NULL,
    CONSTRAINT pk_juego_digital PRIMARY KEY (videojuego_id),
    CONSTRAINT fk_digital_videojuego FOREIGN KEY (videojuego_id)
        REFERENCES videojuego (id) ON DELETE CASCADE
);

-- Datos propios de los juegos físicos
CREATE TABLE juego_fisico (
    videojuego_id  INT  NOT NULL,
    dlc_incluidos  INT  NOT NULL,
    CONSTRAINT pk_juego_fisico PRIMARY KEY (videojuego_id),
    CONSTRAINT fk_fisico_videojuego FOREIGN KEY (videojuego_id)
        REFERENCES videojuego (id) ON DELETE CASCADE,
    CONSTRAINT ck_fisico_dlc CHECK (dlc_incluidos >= 0)
);

-- Datos iniciales
INSERT INTO tipo_videojuego (id_tipo, descripcion) VALUES (1, 'Juego Digital');
INSERT INTO tipo_videojuego (id_tipo, descripcion) VALUES (2, 'Juego Físico');
