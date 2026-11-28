package cl.duoc.fitzona.model;

/**
 * Plan con entrenador personal.
 * Costo: base $40.000; si no rindió la evaluación física, recargo del 20%.
 */
public class PlanPersonal extends PlanGimnasio implements ConCasillero {

    public static final String TIPO = "Plan Personal";
    private static final double COSTO_BASE = 40000;
    private static final double RECARGO = 0.2;

    private String entrenador;
    private boolean evaluacionFisica;
    private boolean casillero;

    public PlanPersonal(String codigoPlan, int duracionMeses, int sesionesMensuales,
                        String entrenador, boolean evaluacionFisica) {
        super(codigoPlan, duracionMeses, sesionesMensuales);
        setEntrenador(entrenador);
        setEvaluacionFisica(evaluacionFisica);
        this.casillero = false;
    }

    public String getEntrenador() {
        return entrenador;
    }

    public void setEntrenador(String entrenador) {
        if (entrenador == null || entrenador.isBlank()) {
            throw new IllegalArgumentException("El entrenador no puede estar vacío.");
        }
        this.entrenador = entrenador.trim();
    }

    public boolean isEvaluacionFisica() {
        return evaluacionFisica;
    }

    public void setEvaluacionFisica(boolean evaluacionFisica) {
        this.evaluacionFisica = evaluacionFisica;
    }

    @Override
    public boolean tieneCasillero() {
        return casillero;
    }

    @Override
    public void asignarCasillero() {
        this.casillero = true;
    }

    @Override
    public double calcularCosto() {
        if (!evaluacionFisica) {
            return COSTO_BASE + COSTO_BASE * RECARGO;
        }
        return COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
