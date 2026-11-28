package cl.duoc.fitzona.model;

/** Contrato de los planes que pueden tener un casillero asignado. */
public interface ConCasillero {

    /** @return true si el plan tiene casillero asignado */
    boolean tieneCasillero();

    /** Asigna un casillero al plan. */
    void asignarCasillero();
}
