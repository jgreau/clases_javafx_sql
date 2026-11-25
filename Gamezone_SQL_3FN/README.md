# GameZone SQL en 3FN

Versión de `GameZone_SQL` con la base normalizada a **tercera forma normal** (herencia "tabla por subtipo").

| Tabla | Columnas |
|---|---|
| `videojuego` | `id` PK, `tipo`, `titulo`, `anio_lanzamiento`, `tamanio_gb` |
| `juego_digital` | `videojuego_id` PK/FK, `plataforma`, `parche_dia_uno`, `acceso_anticipado` |
| `juego_fisico` | `videojuego_id` PK/FK, `dlc_incluidos` |

Antes todo estaba en una tabla con columnas en NULL según el tipo. Ahora cada dato está en la tabla de su tipo,
sin NULL de relleno, y cada atributo depende solo de la clave de su tabla (1FN, 2FN y 3FN).
Solo cambió `VideojuegoSqlDao` (JOIN al leer, transacción al insertar y eliminar); controlador, repositorio y vista son los mismos.
El script equivalente está en `sql/esquema_3fn.sql`.

```bash
mvn javafx:run
```

Para usar MySQL, edita `src/main/resources/db.properties`.
Si ya tenías datos en la tabla antigua `videojuego` de `GameZone_SQL`, usa una base nueva (este esquema usa otra estructura con el mismo nombre de tabla).
