package cl.duoc.costaserena.repository;

import cl.duoc.costaserena.dao.HabitacionDao;
import cl.duoc.costaserena.model.Habitacion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Centraliza las operaciones sobre la colección de habitaciones y delega en el DAO el almacenamiento.
 * Cada cambio se ejecuta primero en el DAO, de modo que la memoria y la base de datos siempre coinciden.
 */
public class HabitacionRepository {

    private final HabitacionDao dao;
    private final List<Habitacion> habitaciones = new ArrayList<>();

    public HabitacionRepository(HabitacionDao dao) {
        this.dao = dao;
    }

    /** Carga en memoria los datos guardados en la base de datos. */
    public void cargar() {
        habitaciones.clear();
        habitaciones.addAll(dao.listarTodas());
    }

    /** @return vista de solo lectura de la colección */
    public List<Habitacion> listar() {
        return Collections.unmodifiableList(habitaciones);
    }

    /** Guarda en el DAO y, solo si funcionó, agrega a la lista en memoria. */
    public void agregar(Habitacion nueva) {
        dao.insertar(nueva);              // si falla, lanza PersistenciaException y la lista no cambia
        habitaciones.add(nueva);
    }

    /** Elimina en el DAO y, solo si funcionó, quita de la lista en memoria. */
    public void eliminar(Habitacion existente) {
        dao.eliminar(existente.getId());
        habitaciones.removeIf(c -> c.getId() == existente.getId());
    }
}
