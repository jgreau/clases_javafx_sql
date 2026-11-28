package cl.duoc.gamezone.dao;

import cl.duoc.gamezone.database.DatabaseConnection;
import cl.duoc.gamezone.model.JuegoDigital;
import cl.duoc.gamezone.model.JuegoFisico;
import cl.duoc.gamezone.model.Videojuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link VideojuegoDao} con SQL (SQLite o MySQL) en tercera forma normal.
 * <p>
 * Esquema (herencia "tabla por subtipo"):
 * <pre>
 *   videojuego     (id PK, tipo, titulo, anio_lanzamiento, tamanio_gb)        -- datos comunes
 *   juego_digital  (videojuego_id PK/FK, plataforma, parche_dia_uno, acceso_anticipado)
 *   juego_fisico   (videojuego_id PK/FK, dlc_incluidos)
 * </pre>
 * No hay columnas en NULL "porque no aplican": cada dato vive solo en la tabla del tipo al que pertenece,
 * y todo atributo depende únicamente de la clave de su tabla (sin dependencias parciales ni transitivas).
 */
public class VideojuegoSqlDao implements VideojuegoDao {

    private static final String TIPO_DIGITAL = "DIGITAL";
    private static final String TIPO_FISICO = "FISICO";

    public VideojuegoSqlDao() {
        crearTablasSiNoExisten();
    }

    @Override
    public List<Videojuego> listarTodos() {
        List<Videojuego> lista = new ArrayList<>();
        // LEFT JOIN: cada videojuego tiene fila en exactamente una de las dos tablas de subtipo.
        String sql = "SELECT v.id, v.tipo, v.titulo, v.anio_lanzamiento, v.tamanio_gb, "
                   + "d.plataforma, d.parche_dia_uno, d.acceso_anticipado, f.dlc_incluidos "
                   + "FROM videojuego v "
                   + "LEFT JOIN juego_digital d ON d.videojuego_id = v.id "
                   + "LEFT JOIN juego_fisico f ON f.videojuego_id = v.id "
                   + "ORDER BY v.id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los videojuegos.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Videojuego v) {
        String sqlBase = "INSERT INTO videojuego(tipo, titulo, anio_lanzamiento, tamanio_gb) VALUES (?, ?, ?, ?)";
        String sqlDigital = "INSERT INTO juego_digital(videojuego_id, plataforma, parche_dia_uno, acceso_anticipado) "
                          + "VALUES (?, ?, ?, ?)";
        String sqlFisico = "INSERT INTO juego_fisico(videojuego_id, dlc_incluidos) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);          // las dos inserciones se guardan juntas o ninguna
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(sqlBase, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, v instanceof JuegoDigital ? TIPO_DIGITAL : TIPO_FISICO);
                    ps.setString(2, v.getTitulo());
                    ps.setInt(3, v.getAnioLanzamiento());
                    ps.setDouble(4, v.getTamanioGb());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        id = claves.getInt(1);
                    }
                }

                if (v instanceof JuegoDigital d) {
                    try (PreparedStatement ps = con.prepareStatement(sqlDigital)) {
                        ps.setInt(1, id);
                        ps.setString(2, d.getPlataforma());
                        ps.setBoolean(3, d.isParcheDiaUno());
                        ps.setBoolean(4, d.tieneAccesoAnticipado());
                        ps.executeUpdate();
                    }
                } else if (v instanceof JuegoFisico f) {
                    try (PreparedStatement ps = con.prepareStatement(sqlFisico)) {
                        ps.setInt(1, id);
                        ps.setInt(2, f.getDlcIncluidos());
                        ps.executeUpdate();
                    }
                }
                con.commit();
                v.setId(id);                   // solo se asigna si todo se guardó
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el videojuego.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        // Primero las filas hijas y luego la padre (SQLite no aplica ON DELETE CASCADE si no se activa la pragma).
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                for (String sql : new String[] {
                        "DELETE FROM juego_digital WHERE videojuego_id = ?",
                        "DELETE FROM juego_fisico WHERE videojuego_id = ?",
                        "DELETE FROM videojuego WHERE id = ?"}) {
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el videojuego.", e);
        }
    }

    /** Convierte una fila del JOIN en el subtipo que indica la columna "tipo". */
    private Videojuego mapear(ResultSet rs) throws SQLException {
        String titulo = rs.getString("titulo");
        int anio = rs.getInt("anio_lanzamiento");
        double tamanio = rs.getDouble("tamanio_gb");

        Videojuego resultado;
        if (TIPO_DIGITAL.equals(rs.getString("tipo"))) {
            JuegoDigital digital = new JuegoDigital(titulo, anio, tamanio,
                    rs.getString("plataforma"), rs.getBoolean("parche_dia_uno"));
            if (rs.getBoolean("acceso_anticipado")) {
                digital.activarAccesoAnticipado();
            }
            resultado = digital;
        } else {
            resultado = new JuegoFisico(titulo, anio, tamanio, rs.getInt("dlc_incluidos"));
        }
        resultado.setId(rs.getInt("id"));
        return resultado;
    }

    /** Crea las tablas la primera vez, para que la aplicación funcione sin preparar nada a mano. */
    private void crearTablasSiNoExisten() {
        boolean mysql = DatabaseConnection.esMySql();
        String[] sentencias = mysql
            ? new String[] {
                "CREATE TABLE IF NOT EXISTS videojuego ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('DIGITAL','FISICO')), "
                + "titulo VARCHAR(150) NOT NULL, anio_lanzamiento INT NOT NULL, tamanio_gb DOUBLE NOT NULL)",
                "CREATE TABLE IF NOT EXISTS juego_digital ("
                + "videojuego_id INT PRIMARY KEY, plataforma VARCHAR(60) NOT NULL, "
                + "parche_dia_uno BOOLEAN NOT NULL, acceso_anticipado BOOLEAN NOT NULL, "
                + "FOREIGN KEY (videojuego_id) REFERENCES videojuego(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS juego_fisico ("
                + "videojuego_id INT PRIMARY KEY, dlc_incluidos INT NOT NULL, "
                + "FOREIGN KEY (videojuego_id) REFERENCES videojuego(id) ON DELETE CASCADE)"}
            : new String[] {
                "CREATE TABLE IF NOT EXISTS videojuego ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tipo TEXT NOT NULL CHECK (tipo IN ('DIGITAL','FISICO')), "
                + "titulo TEXT NOT NULL, anio_lanzamiento INTEGER NOT NULL, tamanio_gb REAL NOT NULL)",
                "CREATE TABLE IF NOT EXISTS juego_digital ("
                + "videojuego_id INTEGER PRIMARY KEY, plataforma TEXT NOT NULL, "
                + "parche_dia_uno INTEGER NOT NULL, acceso_anticipado INTEGER NOT NULL, "
                + "FOREIGN KEY (videojuego_id) REFERENCES videojuego(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS juego_fisico ("
                + "videojuego_id INTEGER PRIMARY KEY, dlc_incluidos INTEGER NOT NULL, "
                + "FOREIGN KEY (videojuego_id) REFERENCES videojuego(id) ON DELETE CASCADE)"};

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement()) {
            for (String sql : sentencias) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo preparar la base de datos.", e);
        }
    }
}
