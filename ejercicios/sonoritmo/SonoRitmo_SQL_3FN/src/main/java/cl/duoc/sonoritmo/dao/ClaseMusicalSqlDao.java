package cl.duoc.sonoritmo.dao;

import cl.duoc.sonoritmo.database.DatabaseConnection;
import cl.duoc.sonoritmo.model.ClaseGrupal;
import cl.duoc.sonoritmo.model.ClaseIndividual;
import cl.duoc.sonoritmo.model.ClaseMusical;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link ClaseMusicalDao} con SQL (SQLite o MySQL) en tercera forma normal.
 * <pre>
 *   clase_musical    (id PK, tipo, codigo_clase UNIQUE, duracion_meses, cupo_maximo)   -- datos comunes
 *   clase_individual (clase_id PK/FK, instrumento, evaluacion_nivel, sala_privada)
 *   clase_grupal     (clase_id PK/FK, integrantes)
 * </pre>
 * Cada dato vive solo en la tabla de su tipo (sin columnas NULL de relleno) y depende únicamente
 * de la clave de su tabla. El código de clase es clave candidata (UNIQUE) y el id es la clave sustituta.
 */
public class ClaseMusicalSqlDao implements ClaseMusicalDao {

    private static final String TIPO_INDIVIDUAL = "INDIVIDUAL";
    private static final String TIPO_GRUPAL = "GRUPAL";

    public ClaseMusicalSqlDao() {
        crearTablasSiNoExisten();
    }

    @Override
    public List<ClaseMusical> listarTodas() {
        List<ClaseMusical> lista = new ArrayList<>();
        String sql = "SELECT c.id, c.tipo, c.codigo_clase, c.duracion_meses, c.cupo_maximo, "
                   + "i.instrumento, i.evaluacion_nivel, i.sala_privada, g.integrantes "
                   + "FROM clase_musical c "
                   + "LEFT JOIN clase_individual i ON i.clase_id = c.id "
                   + "LEFT JOIN clase_grupal g ON g.clase_id = c.id "
                   + "ORDER BY c.id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer las clases.", e);
        }
        return lista;
    }

    @Override
    public void insertar(ClaseMusical c) {
        String sqlBase = "INSERT INTO clase_musical(tipo, codigo_clase, duracion_meses, cupo_maximo) VALUES (?, ?, ?, ?)";
        String sqlIndividual = "INSERT INTO clase_individual(clase_id, instrumento, evaluacion_nivel, sala_privada) "
                             + "VALUES (?, ?, ?, ?)";
        String sqlGrupal = "INSERT INTO clase_grupal(clase_id, integrantes) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);          // las dos inserciones se guardan juntas o ninguna
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(sqlBase, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, c instanceof ClaseIndividual ? TIPO_INDIVIDUAL : TIPO_GRUPAL);
                    ps.setString(2, c.getCodigoClase());
                    ps.setInt(3, c.getDuracionMeses());
                    ps.setInt(4, c.getCupoMaximo());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        id = claves.getInt(1);
                    }
                }

                if (c instanceof ClaseIndividual i) {
                    try (PreparedStatement ps = con.prepareStatement(sqlIndividual)) {
                        ps.setInt(1, id);
                        ps.setString(2, i.getInstrumento());
                        ps.setBoolean(3, i.isEvaluacionNivel());
                        ps.setBoolean(4, i.tieneSalaPrivada());
                        ps.executeUpdate();
                    }
                } else if (c instanceof ClaseGrupal g) {
                    try (PreparedStatement ps = con.prepareStatement(sqlGrupal)) {
                        ps.setInt(1, id);
                        ps.setInt(2, g.getIntegrantes());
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
                throw new PersistenciaException("Ya existe una clase con el código " + c.getCodigoClase() + ".", e);
            }
            throw new PersistenciaException("No se pudo guardar la clase.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        // Primero las filas hijas y luego la padre (SQLite no aplica ON DELETE CASCADE si no se activa la pragma).
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                for (String sql : new String[] {
                        "DELETE FROM clase_individual WHERE clase_id = ?",
                        "DELETE FROM clase_grupal WHERE clase_id = ?",
                        "DELETE FROM clase_musical WHERE id = ?"}) {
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
            throw new PersistenciaException("No se pudo eliminar la clase.", e);
        }
    }

    /** Convierte una fila del JOIN en el subtipo que indica la columna "tipo". */
    private ClaseMusical mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo_clase");
        int duracion = rs.getInt("duracion_meses");
        int cupo = rs.getInt("cupo_maximo");

        ClaseMusical resultado;
        if (TIPO_INDIVIDUAL.equals(rs.getString("tipo"))) {
            ClaseIndividual individual = new ClaseIndividual(codigo, duracion, cupo,
                    rs.getString("instrumento"), rs.getBoolean("evaluacion_nivel"));
            if (rs.getBoolean("sala_privada")) {
                individual.asignarSalaPrivada();
            }
            resultado = individual;
        } else {
            resultado = new ClaseGrupal(codigo, duracion, cupo, rs.getInt("integrantes"));
        }
        resultado.setId(rs.getInt("id"));
        return resultado;
    }

    /** Crea las tablas la primera vez, para que la aplicación funcione sin preparar nada a mano. */
    private void crearTablasSiNoExisten() {
        String[] sentencias = DatabaseConnection.esMySql()
            ? new String[] {
                "CREATE TABLE IF NOT EXISTS clase_musical ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "tipo VARCHAR(12) NOT NULL CHECK (tipo IN ('INDIVIDUAL','GRUPAL')), "
                + "codigo_clase VARCHAR(40) NOT NULL UNIQUE, "
                + "duracion_meses INT NOT NULL, cupo_maximo INT NOT NULL)",
                "CREATE TABLE IF NOT EXISTS clase_individual ("
                + "clase_id INT PRIMARY KEY, instrumento VARCHAR(60) NOT NULL, "
                + "evaluacion_nivel BOOLEAN NOT NULL, sala_privada BOOLEAN NOT NULL, "
                + "FOREIGN KEY (clase_id) REFERENCES clase_musical(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS clase_grupal ("
                + "clase_id INT PRIMARY KEY, integrantes INT NOT NULL, "
                + "FOREIGN KEY (clase_id) REFERENCES clase_musical(id) ON DELETE CASCADE)"}
            : new String[] {
                "CREATE TABLE IF NOT EXISTS clase_musical ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tipo TEXT NOT NULL CHECK (tipo IN ('INDIVIDUAL','GRUPAL')), "
                + "codigo_clase TEXT NOT NULL UNIQUE, "
                + "duracion_meses INTEGER NOT NULL, cupo_maximo INTEGER NOT NULL)",
                "CREATE TABLE IF NOT EXISTS clase_individual ("
                + "clase_id INTEGER PRIMARY KEY, instrumento TEXT NOT NULL, "
                + "evaluacion_nivel INTEGER NOT NULL, sala_privada INTEGER NOT NULL, "
                + "FOREIGN KEY (clase_id) REFERENCES clase_musical(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS clase_grupal ("
                + "clase_id INTEGER PRIMARY KEY, integrantes INTEGER NOT NULL, "
                + "FOREIGN KEY (clase_id) REFERENCES clase_musical(id) ON DELETE CASCADE)"};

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
