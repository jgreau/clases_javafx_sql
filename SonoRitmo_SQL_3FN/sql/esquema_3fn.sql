-- SonoRitmo en 3FN (MySQL). En SQLite usar INTEGER PRIMARY KEY AUTOINCREMENT y TEXT/INTEGER.
CREATE TABLE clase_musical (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    tipo           VARCHAR(12) NOT NULL CHECK (tipo IN ('INDIVIDUAL','GRUPAL')),
    codigo_clase   VARCHAR(40) NOT NULL UNIQUE,
    duracion_meses INT NOT NULL,
    cupo_maximo    INT NOT NULL
);

CREATE TABLE clase_individual (
    clase_id         INT PRIMARY KEY,
    instrumento      VARCHAR(60) NOT NULL,
    evaluacion_nivel BOOLEAN NOT NULL,
    sala_privada     BOOLEAN NOT NULL,
    FOREIGN KEY (clase_id) REFERENCES clase_musical(id) ON DELETE CASCADE
);

CREATE TABLE clase_grupal (
    clase_id    INT PRIMARY KEY,
    integrantes INT NOT NULL,
    FOREIGN KEY (clase_id) REFERENCES clase_musical(id) ON DELETE CASCADE
);
