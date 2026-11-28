package cl.duoc.sonoritmo.repository;

import cl.duoc.sonoritmo.dao.ClaseMusicalDao;
import cl.duoc.sonoritmo.model.ClaseMusical;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Centraliza las operaciones sobre la colección de clases y delega en el DAO el almacenamiento.
 * Cada cambio se ejecuta primero en el DAO, de modo que la memoria y la base de datos siempre coinciden.
 */
public class ClaseMusicalRepository {

    private final ClaseMusicalDao dao;
    private final List<ClaseMusical> clases = new ArrayList<>();

    public ClaseMusicalRepository(ClaseMusicalDao dao) {
        this.dao = dao;
    }

    /** Carga en memoria los datos guardados en la base de datos. */
    public void cargar() {
        clases.clear();
        clases.addAll(dao.listarTodas());
    }

    /** @return vista de solo lectura de la colección */
    public List<ClaseMusical> listar() {
        return Collections.unmodifiableList(clases);
    }

    /** Guarda en el DAO y, solo si funcionó, agrega a la lista en memoria. */
    public void agregar(ClaseMusical nueva) {
        dao.insertar(nueva);              // si falla, lanza PersistenciaException y la lista no cambia
        clases.add(nueva);
    }

    /** Elimina en el DAO y, solo si funcionó, quita de la lista en memoria. */
    public void eliminar(ClaseMusical existente) {
        dao.eliminar(existente.getId());
        clases.removeIf(c -> c.getId() == existente.getId());
    }
}
