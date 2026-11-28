# CostaSerena SQL en 3FN

Caso CostaSerena (solución JavaFX con JSON) migrado a SQL (SQLite por defecto, MySQL opcional) con la base en **tercera forma normal**.

| Tabla | Columnas |
|---|---|
| `habitacion` | `id` PK, `tipo`, `numero` UNIQUE, `piso`, `capacidad` |
| `habitacion_suite` | `habitacion_id` PK/FK, `vista`, `desayuno_buffet`, `late_checkout` |
| `habitacion_estandar` | `habitacion_id` PK/FK, `camas_adicionales` |

Cada dato está en la tabla de su tipo (sin NULL de relleno) y depende solo de la clave de su tabla.
Cambios respecto al caso JSON: modelo con `id`, `HabitacionSqlDao` (JOIN al leer, transacción al guardar), `DatabaseConnection`,
repositorio que delega en el DAO, y `pom.xml` con los drivers (Gson ya no se usa). Script equivalente en `sql/esquema_3fn.sql`.

```bash
mvn javafx:run
```

Para MySQL, edita `src/main/resources/db.properties`.
