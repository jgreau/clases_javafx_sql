# SonoRitmo SQL en 3FN

Caso SonoRitmo (solución JavaFX con JSON) migrado a SQL (SQLite por defecto, MySQL opcional) con la base en **tercera forma normal**.

| Tabla | Columnas |
|---|---|
| `clase_musical` | `id` PK, `tipo`, `codigo_clase` UNIQUE, `duracion_meses`, `cupo_maximo` |
| `clase_individual` | `clase_id` PK/FK, `instrumento`, `evaluacion_nivel`, `sala_privada` |
| `clase_grupal` | `clase_id` PK/FK, `integrantes` |

Cada dato está en la tabla de su tipo (sin NULL de relleno) y depende solo de la clave de su tabla.
Cambios respecto al caso JSON: modelo con `id`, `ClaseMusicalSqlDao` (JOIN al leer, transacción al guardar), `DatabaseConnection`,
repositorio que delega en el DAO, y `pom.xml` con los drivers (Gson ya no se usa). Script equivalente en `sql/esquema_3fn.sql`.

```bash
mvn javafx:run
```

Para MySQL, edita `src/main/resources/db.properties`.
