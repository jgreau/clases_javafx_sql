package cl.duoc.fitzona.dao;

import cl.duoc.fitzona.conexion.ConexionBD;
import cl.duoc.fitzona.model.PlanGimnasio;
import cl.duoc.fitzona.model.PlanGrupal;
import cl.duoc.fitzona.model.PlanPersonal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implementación sobre el esquema en 3FN: plan_gimnasio, plan_personal y plan_grupal. */
public class PlanGimnasioJdbcDAO implements PlanGimnasioDAO {

    private static final int TIPO_PERSONAL = 1;
    private static final int TIPO_GRUPAL = 2;

    private static final String SQL_LEER =
            "SELECT p.id, p.id_tipo, p.codigo_plan, p.duracion_meses, p.sesiones_mensuales, "
            + "i.entrenador, i.evaluacion_fisica, i.casillero, g.clases_semanales "
            + "FROM plan_gimnasio p "
            + "LEFT JOIN plan_personal i ON i.plan_id = p.id "
            + "LEFT JOIN plan_grupal g ON g.plan_id = p.id "
            + "ORDER BY p.id";

    private static final String SQL_INSERTAR_BASE =
            "INSERT INTO plan_gimnasio (id_tipo, codigo_plan, duracion_meses, sesiones_mensuales) "
            + "VALUES (?, ?, ?, ?)";

    private static final String SQL_INSERTAR_PERSONAL =
            "INSERT INTO plan_personal (plan_id, entrenador, evaluacion_fisica, casillero) "
            + "VALUES (?, ?, ?, ?)";

    private static final String SQL_INSERTAR_GRUPAL =
            "INSERT INTO plan_grupal (plan_id, clases_semanales) VALUES (?, ?)";

    private static final String SQL_ACTUALIZAR_BASE =
            "UPDATE plan_gimnasio SET codigo_plan = ?, duracion_meses = ?, "
            + "sesiones_mensuales = ? WHERE id = ?";

    private static final String SQL_ACTUALIZAR_PERSONAL =
            "UPDATE plan_personal SET entrenador = ?, evaluacion_fisica = ?, casillero = ? "
            + "WHERE plan_id = ?";

    private static final String SQL_ACTUALIZAR_GRUPAL =
            "UPDATE plan_grupal SET clases_semanales = ? WHERE plan_id = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM plan_gimnasio WHERE id = ?";

    @Override
    public List<PlanGimnasio> obtenerTodos() throws PersistenciaException {
        List<PlanGimnasio> planes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                planes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los planes.", e);
        }
        return planes;
    }

    @Override
    public void insertar(PlanGimnasio plan) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id = insertarBase(con, plan);
                insertarDetalle(con, id, plan);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar el plan " + plan.getCodigoPlan() + ".", e);
        }
    }

    @Override
    public void actualizar(PlanGimnasio plan) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                actualizarBase(con, plan);
                actualizarDetalle(con, plan);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible actualizar el plan " + plan.getCodigoPlan() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String error = "No fue posible eliminar el plan.";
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

    private int insertarBase(Connection con, PlanGimnasio plan) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                SQL_INSERTAR_BASE, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, plan instanceof PlanPersonal ? TIPO_PERSONAL : TIPO_GRUPAL);
            ps.setString(2, plan.getCodigoPlan());
            ps.setInt(3, plan.getDuracionMeses());
            ps.setInt(4, plan.getSesionesMensuales());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    private void insertarDetalle(Connection con, int id, PlanGimnasio plan) throws SQLException {
        if (plan instanceof PlanPersonal personal) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_PERSONAL)) {
                ps.setInt(1, id);
                ps.setString(2, personal.getEntrenador());
                ps.setBoolean(3, personal.isEvaluacionFisica());
                ps.setBoolean(4, personal.tieneCasillero());
                ps.executeUpdate();
            }
        } else if (plan instanceof PlanGrupal grupal) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_GRUPAL)) {
                ps.setInt(1, id);
                ps.setInt(2, grupal.getClasesSemanales());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarBase(Connection con, PlanGimnasio plan) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_BASE)) {
            ps.setString(1, plan.getCodigoPlan());
            ps.setInt(2, plan.getDuracionMeses());
            ps.setInt(3, plan.getSesionesMensuales());
            ps.setInt(4, plan.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe el plan con id " + plan.getId());
            }
        }
    }

    private void actualizarDetalle(Connection con, PlanGimnasio plan) throws SQLException {
        if (plan instanceof PlanPersonal personal) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_PERSONAL)) {
                ps.setString(1, personal.getEntrenador());
                ps.setBoolean(2, personal.isEvaluacionFisica());
                ps.setBoolean(3, personal.tieneCasillero());
                ps.setInt(4, plan.getId());
                ps.executeUpdate();
            }
        } else if (plan instanceof PlanGrupal grupal) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_GRUPAL)) {
                ps.setInt(1, grupal.getClasesSemanales());
                ps.setInt(2, plan.getId());
                ps.executeUpdate();
            }
        }
    }

    private PlanGimnasio mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo_plan");
        int duracion = rs.getInt("duracion_meses");
        int sesiones = rs.getInt("sesiones_mensuales");
        PlanGimnasio plan;
        if (rs.getInt("id_tipo") == TIPO_PERSONAL) {
            PlanPersonal personal = new PlanPersonal(codigo, duracion, sesiones,
                    rs.getString("entrenador"), rs.getBoolean("evaluacion_fisica"));
            if (rs.getBoolean("casillero")) {
                personal.asignarCasillero();
            }
            plan = personal;
        } else {
            plan = new PlanGrupal(codigo, duracion, sesiones, rs.getInt("clases_semanales"));
        }
        plan.setId(rs.getInt("id"));
        return plan;
    }
}
