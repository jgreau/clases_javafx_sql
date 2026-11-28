package cl.duoc.gamezone.dao;

import cl.duoc.gamezone.conexion.ConexionBD;
import cl.duoc.gamezone.model.JuegoDigital;
import cl.duoc.gamezone.model.JuegoFisico;
import cl.duoc.gamezone.model.Videojuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación sobre el esquema en 3FN: videojuego, juego_digital y juego_fisico. */
public class VideojuegoJdbcDAO implements VideojuegoDAO {

    private static final int TIPO_DIGITAL = 1;
    private static final int TIPO_FISICO = 2;

    private static final String SQL_LEER =
            "SELECT v.id, v.id_tipo, v.titulo, v.anio_lanzamiento, v.tamanio_gb, "
            + "d.plataforma, d.parche_dia_uno, d.acceso_anticipado, f.dlc_incluidos "
            + "FROM videojuego v "
            + "LEFT JOIN juego_digital d ON d.videojuego_id = v.id "
            + "LEFT JOIN juego_fisico f ON f.videojuego_id = v.id "
            + "ORDER BY v.id";

    private static final String SQL_INSERTAR_BASE =
            "INSERT INTO videojuego (id_tipo, titulo, anio_lanzamiento, tamanio_gb) "
            + "VALUES (?, ?, ?, ?)";

    private static final String SQL_INSERTAR_DIGITAL =
            "INSERT INTO juego_digital (videojuego_id, plataforma, parche_dia_uno, acceso_anticipado) "
            + "VALUES (?, ?, ?, ?)";

    private static final String SQL_INSERTAR_FISICO =
            "INSERT INTO juego_fisico (videojuego_id, dlc_incluidos) VALUES (?, ?)";

    private static final String SQL_ACTUALIZAR_BASE =
            "UPDATE videojuego SET titulo = ?, anio_lanzamiento = ?, tamanio_gb = ? WHERE id = ?";

    private static final String SQL_ACTUALIZAR_DIGITAL =
            "UPDATE juego_digital SET plataforma = ?, parche_dia_uno = ?, acceso_anticipado = ? "
            + "WHERE videojuego_id = ?";

    private static final String SQL_ACTUALIZAR_FISICO =
            "UPDATE juego_fisico SET dlc_incluidos = ? WHERE videojuego_id = ?";

    // La fila del subtipo la borra la base con ON DELETE CASCADE.
    private static final String SQL_ELIMINAR = "DELETE FROM videojuego WHERE id = ?";

    @Override
    public List<Videojuego> obtenerTodos() throws PersistenciaException {
        List<Videojuego> videojuegos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                videojuegos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los videojuegos.", e);
        }
        return videojuegos;
    }

    @Override
    public void insertar(Videojuego videojuego) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id = insertarBase(con, videojuego);
                insertarDetalle(con, id, videojuego);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar el videojuego " + videojuego.getTitulo() + ".", e);
        }
    }

    @Override
    public void actualizar(Videojuego videojuego) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                actualizarBase(con, videojuego);
                actualizarDetalle(con, videojuego);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible actualizar el videojuego " + videojuego.getTitulo() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String error = "No fue posible eliminar el videojuego.";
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

    private int insertarBase(Connection con, Videojuego videojuego) throws SQLException {
        // Pedir la columna "id" por su nombre sirve tanto en MySQL como en Oracle.
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_BASE, new String[] {"id"})) {
            ps.setInt(1, videojuego instanceof JuegoDigital ? TIPO_DIGITAL : TIPO_FISICO);
            ps.setString(2, videojuego.getTitulo());
            ps.setInt(3, videojuego.getAnioLanzamiento());
            ps.setDouble(4, videojuego.getTamanioGb());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base no devolvió el id generado.");
                }
                return claves.getInt(1);
            }
        }
    }

    private void insertarDetalle(Connection con, int id, Videojuego videojuego) throws SQLException {
        if (videojuego instanceof JuegoDigital digital) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_DIGITAL)) {
                ps.setInt(1, id);                       // videojuego_id = id generado
                ps.setString(2, digital.getPlataforma());
                ps.setBoolean(3, digital.isParcheDiaUno());
                ps.setBoolean(4, digital.tieneAccesoAnticipado());
                ps.executeUpdate();
            }
        } else if (videojuego instanceof JuegoFisico fisico) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_FISICO)) {
                ps.setInt(1, id);                       // videojuego_id = id generado
                ps.setInt(2, fisico.getDlcIncluidos());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarBase(Connection con, Videojuego videojuego) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_BASE)) {
            ps.setString(1, videojuego.getTitulo());
            ps.setInt(2, videojuego.getAnioLanzamiento());
            ps.setDouble(3, videojuego.getTamanioGb());
            ps.setInt(4, videojuego.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe el videojuego con id " + videojuego.getId());
            }
        }
    }

    private void actualizarDetalle(Connection con, Videojuego videojuego) throws SQLException {
        if (videojuego instanceof JuegoDigital digital) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_DIGITAL)) {
                ps.setString(1, digital.getPlataforma());
                ps.setBoolean(2, digital.isParcheDiaUno());
                ps.setBoolean(3, digital.tieneAccesoAnticipado());
                ps.setInt(4, videojuego.getId());
                ps.executeUpdate();
            }
        } else if (videojuego instanceof JuegoFisico fisico) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_FISICO)) {
                ps.setInt(1, fisico.getDlcIncluidos());
                ps.setInt(2, videojuego.getId());
                ps.executeUpdate();
            }
        }
    }

    private Videojuego mapear(ResultSet rs) throws SQLException {
        String titulo = rs.getString("titulo");
        int anio = rs.getInt("anio_lanzamiento");
        double tamanio = rs.getDouble("tamanio_gb");
        Videojuego videojuego;
        if (rs.getInt("id_tipo") == TIPO_DIGITAL) {
            JuegoDigital digital = new JuegoDigital(titulo, anio, tamanio,
                    rs.getString("plataforma"), rs.getBoolean("parche_dia_uno"));
            if (rs.getBoolean("acceso_anticipado")) {
                digital.activarAccesoAnticipado();
            }
            videojuego = digital;
        } else {
            videojuego = new JuegoFisico(titulo, anio, tamanio, rs.getInt("dlc_incluidos"));
        }
        videojuego.setId(rs.getInt("id"));
        return videojuego;
    }
}
