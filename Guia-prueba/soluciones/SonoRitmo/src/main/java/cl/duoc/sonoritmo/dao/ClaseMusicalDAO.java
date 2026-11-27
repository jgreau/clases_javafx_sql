package cl.duoc.sonoritmo.dao;

import cl.duoc.sonoritmo.model.ClaseMusical;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface ClaseMusicalDAO {

    /**
     * @return todas las clases almacenadas, cada una como objeto de su tipo
     *         (ClaseIndividual o ClaseGrupal), con todos sus datos y su identificador.
     */
    List<ClaseMusical> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda una clase nueva con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(ClaseMusical clase) throws PersistenciaException;

    /**
     * Modifica todos los datos de la clase que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(ClaseMusical clase) throws PersistenciaException;

    /**
     * Elimina la clase con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}
