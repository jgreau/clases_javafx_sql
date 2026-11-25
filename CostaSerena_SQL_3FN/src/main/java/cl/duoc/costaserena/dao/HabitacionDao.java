package cl.duoc.costaserena.dao;

import cl.duoc.costaserena.model.Habitacion;
import java.util.List;

/**
 * Operaciones que necesita el repositorio, sin importar cómo se guarden los datos.
 */
public interface HabitacionDao {

    List<Habitacion> listarTodas();

    /** Guarda la habitación y le deja asignado su id. */
    void insertar(Habitacion habitación);

    void eliminar(int id);
}
