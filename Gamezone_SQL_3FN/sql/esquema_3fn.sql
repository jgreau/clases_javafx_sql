-- GameZone en 3FN (MySQL). En SQLite usar INTEGER PRIMARY KEY AUTOINCREMENT y TEXT/REAL/INTEGER.
CREATE TABLE videojuego (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    tipo             VARCHAR(10)  NOT NULL CHECK (tipo IN ('DIGITAL','FISICO')),
    titulo           VARCHAR(150) NOT NULL,
    anio_lanzamiento INT          NOT NULL,
    tamanio_gb       DOUBLE       NOT NULL
);

CREATE TABLE juego_digital (
    videojuego_id     INT PRIMARY KEY,
    plataforma        VARCHAR(60) NOT NULL,
    parche_dia_uno    BOOLEAN     NOT NULL,
    acceso_anticipado BOOLEAN     NOT NULL,
    FOREIGN KEY (videojuego_id) REFERENCES videojuego(id) ON DELETE CASCADE
);

CREATE TABLE juego_fisico (
    videojuego_id  INT PRIMARY KEY,
    dlc_incluidos  INT NOT NULL,
    FOREIGN KEY (videojuego_id) REFERENCES videojuego(id) ON DELETE CASCADE
);
