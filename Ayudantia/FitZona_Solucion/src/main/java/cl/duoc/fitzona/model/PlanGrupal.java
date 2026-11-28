package cl.duoc.fitzona.model;

/**
 * Plan de clases grupales.
 * Costo: base $22.000; si incluye más de 3 clases por semana, recargo del 10%.
 */
public class PlanGrupal extends PlanGimnasio {

    public static final String TIPO = "Plan Grupal";
    private static final double COSTO_BASE = 22000;
    private static final double RECARGO = 0.1;
    private static final int LIMITE_CLASES = 3;

    private int clasesSemanales;

    public PlanGrupal(String codigoPlan, int duracionMeses, int sesionesMensuales, int clasesSemanales) {
        super(codigoPlan, duracionMeses, sesionesMensuales);
        setClasesSemanales(clasesSemanales);
    }

    public int getClasesSemanales() {
        return clasesSemanales;
    }

    public void setClasesSemanales(int clasesSemanales) {
        if (clasesSemanales < 1) {
            throw new IllegalArgumentException("Las clases por semana deben ser mayores que cero.");
        }
        this.clasesSemanales = clasesSemanales;
    }

    @Override
    public double calcularCosto() {
        if (clasesSemanales > LIMITE_CLASES) {
            return COSTO_BASE + COSTO_BASE * RECARGO;
        }
        return COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
