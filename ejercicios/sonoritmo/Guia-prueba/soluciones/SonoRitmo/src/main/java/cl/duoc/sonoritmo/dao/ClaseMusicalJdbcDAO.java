package cl.duoc.sonoritmo.dao;

import cl.duoc.sonoritmo.conexion.ConexionBD;
import cl.duoc.sonoritmo.model.ClaseGrupal;
import cl.duoc.sonoritmo.model.ClaseIndividual;
import cl.duoc.sonoritmo.model.ClaseMusical;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de ClaseMusicalDAO sobre la tabla clase_musical.
 * Cada recurso se declara en un try-with-resources: se cierra aunque ocurra un error.
 */
public class ClaseMusicalJdbcDAO implements ClaseMusicalDAO {

    // Valores de la tabla catálogo tipo_clase.
    private static final int TIPO_INDIVIDUAL = 1;
    private static final int TIPO_GRUPAL = 2;

    private static final String SQL_LEER =
            "SELECT id, id_tipo, codigo_clase, duracion_meses, cupo_maximo, "
            + "instrumento, evaluacion_nivel, sala_privada, integrantes "
            + "FROM clase_musical ORDER BY id";

    // INSERT y UPDATE usan las columnas en el mismo orden para compartir asignarParametros().
    private static final String SQL_INSERTAR =
            "INSERT INTO clase_musical (id_tipo, codigo_clase, duracion_meses, cupo_maximo, "
            + "instrumento, evaluacion_nivel, sala_privada, integrantes) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE clase_musical SET id_tipo = ?, codigo_clase = ?, duracion_meses = ?, "
            + "cupo_maximo = ?, instrumento = ?, evaluacion_nivel = ?, sala_privada = ?, "
            + "integrantes = ? WHERE id = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM clase_musical WHERE id = ?";

    @Override
    public List<ClaseMusical> obtenerTodos() throws PersistenciaException {
        List<ClaseMusical> clases = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clases.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las clases.", e);
        }
        return clases;
    }

    @Override
    public void insertar(ClaseMusical clase) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            asignarParametros(ps, clase);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar la clase " + clase.getCodigoClase() + ".", e);
        }
    }

    @Override
    public void actualizar(ClaseMusical clase) throws PersistenciaException {
        String error = "No fue posible actualizar la clase " + clase.getCodigoClase() + ".";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, clase);
            ps.setInt(9, clase.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(error);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String error = "No fue posible eliminar la clase.";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(error);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
        }
    }

    /** Asigna los parámetros 1 a 8; las columnas del otro tipo quedan en NULL. */
    private void asignarParametros(PreparedStatement ps, ClaseMusical clase) throws SQLException {
        ps.setString(2, clase.getCodigoClase());
        ps.setInt(3, clase.getDuracionMeses());
        ps.setInt(4, clase.getCupoMaximo());

        if (clase instanceof ClaseIndividual individual) {
            ps.setInt(1, TIPO_INDIVIDUAL);
            ps.setString(5, individual.getInstrumento());
            ps.setBoolean(6, individual.isEvaluacionNivel());
            ps.setBoolean(7, individual.tieneSalaPrivada());
            ps.setNull(8, Types.INTEGER);
        } else if (clase instanceof ClaseGrupal grupal) {
            ps.setInt(1, TIPO_GRUPAL);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setInt(8, grupal.getIntegrantes());
        }
    }

    /** Reconstruye el objeto del tipo que indica la columna id_tipo. */
    private ClaseMusical mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo_clase");
        int duracion = rs.getInt("duracion_meses");
        int cupo = rs.getInt("cupo_maximo");

        ClaseMusical clase;
        if (rs.getInt("id_tipo") == TIPO_INDIVIDUAL) {
            ClaseIndividual individual = new ClaseIndividual(codigo, duracion, cupo,
                    rs.getString("instrumento"), rs.getBoolean("evaluacion_nivel"));
            if (rs.getBoolean("sala_privada")) {
                individual.asignarSalaPrivada();
            }
            clase = individual;
        } else {
            clase = new ClaseGrupal(codigo, duracion, cupo, rs.getInt("integrantes"));
        }
        clase.setId(rs.getInt("id"));
        return clase;
    }
}
