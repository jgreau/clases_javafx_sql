package cl.duoc.costaserena.dao;

import cl.duoc.costaserena.database.DatabaseConnection;
import cl.duoc.costaserena.model.HabitacionEstandar;
import cl.duoc.costaserena.model.HabitacionSuite;
import cl.duoc.costaserena.model.Habitacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link HabitacionDao} con SQL (SQLite o MySQL) en tercera forma normal.
 * <pre>
 *   habitacion          (id PK, tipo, numero UNIQUE, piso, capacidad)   -- datos comunes
 *   habitacion_suite    (habitacion_id PK/FK, vista, desayuno_buffet, late_checkout)
 *   habitacion_estandar (habitacion_id PK/FK, camas_adicionales)
 * </pre>
 * Cada dato vive solo en la tabla de su tipo (sin columnas NULL de relleno) y depende únicamente
 * de la clave de su tabla. El número de habitación es clave candidata (UNIQUE) y el id es la clave sustituta.
 */
public class HabitacionSqlDao implements HabitacionDao {

    private static final String TIPO_SUITE = "SUITE";
    private static final String TIPO_ESTANDAR = "ESTANDAR";

    public HabitacionSqlDao() {
        crearTablasSiNoExisten();
    }

    @Override
    public List<Habitacion> listarTodas() {
        List<Habitacion> lista = new ArrayList<>();
        String sql = "SELECT c.id, c.tipo, c.numero, c.piso, c.capacidad, "
                   + "i.vista, i.desayuno_buffet, i.late_checkout, g.camas_adicionales "
                   + "FROM habitacion c "
                   + "LEFT JOIN habitacion_suite i ON i.habitacion_id = c.id "
                   + "LEFT JOIN habitacion_estandar g ON g.habitacion_id = c.id "
                   + "ORDER BY c.id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer las habitaciones.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Habitacion c) {
        String sqlBase = "INSERT INTO habitacion(tipo, numero, piso, capacidad) VALUES (?, ?, ?, ?)";
        String sqlSuite = "INSERT INTO habitacion_suite(habitacion_id, vista, desayuno_buffet, late_checkout) "
                             + "VALUES (?, ?, ?, ?)";
        String sqlEstandar = "INSERT INTO habitacion_estandar(habitacion_id, camas_adicionales) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);          // las dos inserciones se guardan juntas o ninguna
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(sqlBase, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, c instanceof HabitacionSuite ? TIPO_SUITE : TIPO_ESTANDAR);
                    ps.setString(2, c.getNumero());
                    ps.setInt(3, c.getPiso());
                    ps.setInt(4, c.getCapacidad());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        id = claves.getInt(1);
                    }
                }

                if (c instanceof HabitacionSuite i) {
                    try (PreparedStatement ps = con.prepareStatement(sqlSuite)) {
                        ps.setInt(1, id);
                        ps.setString(2, i.getVista());
                        ps.setBoolean(3, i.isDesayunoBuffet());
                        ps.setBoolean(4, i.tieneLateCheckout());
                        ps.executeUpdate();
                    }
                } else if (c instanceof HabitacionEstandar g) {
                    try (PreparedStatement ps = con.prepareStatement(sqlEstandar)) {
                        ps.setInt(1, id);
                        ps.setInt(2, g.getCamasAdicionales());
                        ps.executeUpdate();
                    }
                }
                con.commit();
                c.setId(id);                   // solo se asigna si todo se guardó
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            String detalle = String.valueOf(e.getMessage());
            if (detalle.contains("UNIQUE") || detalle.contains("Duplicate")) {
                throw new PersistenciaException("Ya existe una habitación con el número " + c.getNumero() + ".", e);
            }
            throw new PersistenciaException("No se pudo guardar la habitación.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        // Primero las filas hijas y luego la padre (SQLite no aplica ON DELETE CASCADE si no se activa la pragma).
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                for (String sql : new String[] {
                        "DELETE FROM habitacion_suite WHERE habitacion_id = ?",
                        "DELETE FROM habitacion_estandar WHERE habitacion_id = ?",
                        "DELETE FROM habitacion WHERE id = ?"}) {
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
            throw new PersistenciaException("No se pudo eliminar la habitación.", e);
        }
    }

    /** Convierte una fila del JOIN en el subtipo que indica la columna "tipo". */
    private Habitacion mapear(ResultSet rs) throws SQLException {
        String numero = rs.getString("numero");
        int piso = rs.getInt("piso");
        int capacidad = rs.getInt("capacidad");

        Habitacion resultado;
        if (TIPO_SUITE.equals(rs.getString("tipo"))) {
            HabitacionSuite suite = new HabitacionSuite(numero, piso, capacidad,
                    rs.getString("vista"), rs.getBoolean("desayuno_buffet"));
            if (rs.getBoolean("late_checkout")) {
                suite.activarLateCheckout();
            }
            resultado = suite;
        } else {
            resultado = new HabitacionEstandar(numero, piso, capacidad, rs.getInt("camas_adicionales"));
        }
        resultado.setId(rs.getInt("id"));
        return resultado;
    }

    /** Crea las tablas la primera vez, para que la aplicación funcione sin preparar nada a mano. */
    private void crearTablasSiNoExisten() {
        String[] sentencias = DatabaseConnection.esMySql()
            ? new String[] {
                "CREATE TABLE IF NOT EXISTS habitacion ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('SUITE','ESTANDAR')), "
                + "numero VARCHAR(10) NOT NULL UNIQUE, "
                + "piso INT NOT NULL, capacidad INT NOT NULL)",
                "CREATE TABLE IF NOT EXISTS habitacion_suite ("
                + "habitacion_id INT PRIMARY KEY, vista VARCHAR(60) NOT NULL, "
                + "desayuno_buffet BOOLEAN NOT NULL, late_checkout BOOLEAN NOT NULL, "
                + "FOREIGN KEY (habitacion_id) REFERENCES habitacion(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS habitacion_estandar ("
                + "habitacion_id INT PRIMARY KEY, camas_adicionales INT NOT NULL, "
                + "FOREIGN KEY (habitacion_id) REFERENCES habitacion(id) ON DELETE CASCADE)"}
            : new String[] {
                "CREATE TABLE IF NOT EXISTS habitacion ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tipo TEXT NOT NULL CHECK (tipo IN ('SUITE','ESTANDAR')), "
                + "numero TEXT NOT NULL UNIQUE, "
                + "piso INTEGER NOT NULL, capacidad INTEGER NOT NULL)",
                "CREATE TABLE IF NOT EXISTS habitacion_suite ("
                + "habitacion_id INTEGER PRIMARY KEY, vista TEXT NOT NULL, "
                + "desayuno_buffet INTEGER NOT NULL, late_checkout INTEGER NOT NULL, "
                + "FOREIGN KEY (habitacion_id) REFERENCES habitacion(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS habitacion_estandar ("
                + "habitacion_id INTEGER PRIMARY KEY, camas_adicionales INTEGER NOT NULL, "
                + "FOREIGN KEY (habitacion_id) REFERENCES habitacion(id) ON DELETE CASCADE)"};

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
