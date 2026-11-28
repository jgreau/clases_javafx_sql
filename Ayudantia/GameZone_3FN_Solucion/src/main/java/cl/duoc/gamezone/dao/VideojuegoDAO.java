package cl.duoc.gamezone.dao;

import cl.duoc.gamezone.model.Videojuego;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana lo muestra en el área de mensajes.
 */
public interface VideojuegoDAO {

    /**
     * @return todos los videojuegos almacenados, cada uno como objeto de su tipo
     *         (JuegoDigital o JuegoFisico), con todos sus datos y su identificador.
     */
    List<Videojuego> obtenerTodos() throws PersistenciaException;

    /** Guarda un videojuego nuevo. El identificador lo genera la base de datos. */
    void insertar(Videojuego videojuego) throws PersistenciaException;

    /** Modifica todos los datos del videojuego que tiene el mismo identificador. */
    void actualizar(Videojuego videojuego) throws PersistenciaException;

    /** Elimina el videojuego con el identificador indicado. */
    void eliminar(int id) throws PersistenciaException;
}
