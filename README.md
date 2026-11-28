# clases_javafx_sql

Material de DSY1102 (módulos 3.1 y 3.2): SQL, JDBC y JavaFX con arquitectura `controller → repository → dao`.

## Guías

- `guias/Guia_1_Fundamentos_SQL.pdf`: SQL sin Java.
- `guias/Guia_2_SQL_en_Java.pdf`: instalación, JDBC y paso del DAO con JSON a un DAO con SQL.
- `guias/Guia_3_Ejercicios.pdf`: actividades y ejercicios con soluciones al final.
- `guias/Migracion_GameZone_JSON_a_SQL.pdf`: paso a paso de la migración de GameZone.

## Ejercicios

Los proyectos están en `ejercicios/`, agrupados por caso. Los proyectos JavaFX se ejecutan con `mvn javafx:run`.
"3FN" indica la base normalizada a tercera forma normal (una tabla por subtipo).

| Carpeta | Proyecto | Qué es |
|---|---|---|
| `biblioteca/` | `EjemploBiblioteca/` | Proyecto listo para ejecutar. Ver su README. |
| `gamezone/` | `GameZone_SQL/` | GameZone ya migrado de JSON a SQL. |
| | `Gamezone_SQL_3FN/` | El mismo proyecto en 3FN. |
| | `GameZone_3FN_Base/` y `.zip` | Proyecto base en 3FN, sin repository. |
| | `GameZone_3FN_Solucion/` | Solución del base. |
| `fitzona/` | `FitZona_Base/` y `.zip` | Proyecto base de la ayudantía. |
| | `FitZona_Solucion/` | Solución con una sola tabla de planes. |
| | `FitZona_3FN_Solucion/` | Solución en 3FN. |
| `sonoritmo/` | `Guia-prueba/` | Guía de práctica EP3, con base y solución. |
| | `SonoRitmo_SQL_3FN/` | SonoRitmo en 3FN. |
| `costaserena/` | `CostaSerena_SQL_3FN/` | CostaSerena en 3FN. |

## Ayudantía

- `Ayudantia/Ayudantia_JavaFX_SQL.pdf`: presentación de la ayudantía (usa el caso FitZona).
