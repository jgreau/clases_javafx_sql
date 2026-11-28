package cl.duoc.fitzona.model;

/**
 * Representa a cualquier plan del gimnasio FitZona.
 * Define los datos comunes y delega en cada tipo el cálculo del costo.
 * <p>
 * El identificador (id) vale 0 mientras el plan no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException.
 */
public abstract class PlanGimnasio {

    private int id;
    private String codigoPlan;
    private int duracionMeses;
    private int sesionesMensuales;

    public PlanGimnasio(String codigoPlan, int duracionMeses, int sesionesMensuales) {
        setCodigoPlan(codigoPlan);
        setDuracionMeses(duracionMeses);
        setSesionesMensuales(sesionesMensuales);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoPlan() {
        return codigoPlan;
    }

    public void setCodigoPlan(String codigoPlan) {
        if (codigoPlan == null || codigoPlan.isBlank()) {
            throw new IllegalArgumentException("El código del plan no puede ser nulo ni vacío.");
        }
        this.codigoPlan = codigoPlan.trim();
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        if (duracionMeses < 1 || duracionMeses > 24) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 24 meses.");
        }
        this.duracionMeses = duracionMeses;
    }

    public int getSesionesMensuales() {
        return sesionesMensuales;
    }

    public void setSesionesMensuales(int sesionesMensuales) {
        if (sesionesMensuales < 1) {
            throw new IllegalArgumentException("Las sesiones al mes deben ser mayores que cero.");
        }
        this.sesionesMensuales = sesionesMensuales;
    }

    /** @return costo en pesos según las reglas del tipo de plan */
    public abstract double calcularCosto();

    /** @return nombre del tipo: "Plan Personal" o "Plan Grupal" */
    public abstract String getTipo();
}
