package cl.duoc.fitzona.dao;

import cl.duoc.fitzona.model.PlanGimnasio;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana lo muestra en el área de mensajes.
 */
public interface PlanGimnasioDAO {

    /**
     * @return todos los planes almacenados, cada uno como objeto de su tipo
     *         (PlanPersonal o PlanGrupal), con todos sus datos y su identificador.
     */
    List<PlanGimnasio> obtenerTodos() throws PersistenciaException;

    /** Guarda un plan nuevo. El identificador lo genera la base de datos. */
    void insertar(PlanGimnasio plan) throws PersistenciaException;

    /** Modifica todos los datos del plan que tiene el mismo identificador. */
    void actualizar(PlanGimnasio plan) throws PersistenciaException;

    /** Elimina el plan con el identificador indicado. */
    void eliminar(int id) throws PersistenciaException;
}
