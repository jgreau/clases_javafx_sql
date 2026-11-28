-- CostaSerena en 3FN (MySQL). En SQLite usar INTEGER PRIMARY KEY AUTOINCREMENT y TEXT/INTEGER.
CREATE TABLE habitacion (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    tipo      VARCHAR(10) NOT NULL CHECK (tipo IN ('SUITE','ESTANDAR')),
    numero    VARCHAR(10) NOT NULL UNIQUE,
    piso      INT NOT NULL,
    capacidad INT NOT NULL
);

CREATE TABLE habitacion_suite (
    habitacion_id   INT PRIMARY KEY,
    vista           VARCHAR(60) NOT NULL,
    desayuno_buffet BOOLEAN NOT NULL,
    late_checkout   BOOLEAN NOT NULL,
    FOREIGN KEY (habitacion_id) REFERENCES habitacion(id) ON DELETE CASCADE
);

CREATE TABLE habitacion_estandar (
    habitacion_id     INT PRIMARY KEY,
    camas_adicionales INT NOT NULL,
    FOREIGN KEY (habitacion_id) REFERENCES habitacion(id) ON DELETE CASCADE
);
