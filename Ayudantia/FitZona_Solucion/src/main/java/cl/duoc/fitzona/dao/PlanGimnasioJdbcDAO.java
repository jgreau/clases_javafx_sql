package cl.duoc.fitzona.dao;

import cl.duoc.fitzona.conexion.ConexionBD;
import cl.duoc.fitzona.model.PlanGimnasio;
import cl.duoc.fitzona.model.PlanGrupal;
import cl.duoc.fitzona.model.PlanPersonal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PlanGimnasioJdbcDAO implements PlanGimnasioDAO {

    private static final int TIPO_PERSONAL = 1;
    private static final int TIPO_GRUPAL = 2;

    private static final String SQL_LEER =
            "SELECT id, id_tipo, codigo_plan, duracion_meses, sesiones_mensuales, "
            + "entrenador, evaluacion_fisica, casillero, clases_semanales "
            + "FROM plan_gimnasio ORDER BY id";

    private static final String SQL_INSERTAR =
            "INSERT INTO plan_gimnasio (id_tipo, codigo_plan, duracion_meses, sesiones_mensuales, "
            + "entrenador, evaluacion_fisica, casillero, clases_semanales) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE plan_gimnasio SET id_tipo = ?, codigo_plan = ?, duracion_meses = ?, "
            + "sesiones_mensuales = ?, entrenador = ?, evaluacion_fisica = ?, casillero = ?, "
            + "clases_semanales = ? WHERE id = ?";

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
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            asignarParametros(ps, plan);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar el plan " + plan.getCodigoPlan() + ".", e);
        }
    }

    @Override
    public void actualizar(PlanGimnasio plan) throws PersistenciaException {
        String error = "No fue posible actualizar el plan " + plan.getCodigoPlan() + ".";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, plan);
            ps.setInt(9, plan.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(error);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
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

    private void asignarParametros(PreparedStatement ps, PlanGimnasio plan) throws SQLException {
        ps.setString(2, plan.getCodigoPlan());
        ps.setInt(3, plan.getDuracionMeses());
        ps.setInt(4, plan.getSesionesMensuales());
        if (plan instanceof PlanPersonal personal) {
            ps.setInt(1, TIPO_PERSONAL);
            ps.setString(5, personal.getEntrenador());
            ps.setBoolean(6, personal.isEvaluacionFisica());
            ps.setBoolean(7, personal.tieneCasillero());
            ps.setNull(8, Types.INTEGER);
        } else if (plan instanceof PlanGrupal grupal) {
            ps.setInt(1, TIPO_GRUPAL);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setInt(8, grupal.getClasesSemanales());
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
