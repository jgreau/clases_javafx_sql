package cl.duoc.sonoritmo.dao;

import cl.duoc.sonoritmo.model.ClaseMusical;
import java.util.List;

/**
 * Operaciones que necesita el repositorio, sin importar cómo se guarden los datos.
 */
public interface ClaseMusicalDao {

    List<ClaseMusical> listarTodas();

    /** Guarda la clase y le deja asignado su id. */
    void insertar(ClaseMusical clase);

    void eliminar(int id);
}
