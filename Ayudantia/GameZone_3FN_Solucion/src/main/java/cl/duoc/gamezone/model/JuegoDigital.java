package cl.duoc.gamezone.model;

/**
 * Videojuego en formato digital. Se crea sin acceso anticipado.
 * <p>
 * Precio: base de $19.990; si no tiene el parche del día uno, se incrementa en un 10%.
 */
public class JuegoDigital extends Videojuego implements ConAccesoAnticipado {

    public static final String TIPO = "Juego Digital";
    private static final double PRECIO_BASE = 19990;
    private static final double RECARGO_SIN_PARCHE = 0.10;

    private String plataforma;
    private boolean parcheDiaUno;
    private boolean accesoAnticipado;

    public JuegoDigital(String titulo, int anioLanzamiento, double tamanioGb,
                        String plataforma, boolean parcheDiaUno) {
        super(titulo, anioLanzamiento, tamanioGb);
        setPlataforma(plataforma);
        this.parcheDiaUno = parcheDiaUno;
    }

    public String getPlataforma() {
        return plataforma;
    }

    /** @param plataforma no puede ser nula ni vacía. */
    public void setPlataforma(String plataforma) {
        if (plataforma == null || plataforma.isBlank()) {
            throw new IllegalArgumentException("La plataforma no puede estar vacía.");
        }
        this.plataforma = plataforma.trim();
    }

    public boolean isParcheDiaUno() {
        return parcheDiaUno;
    }

    public void setParcheDiaUno(boolean parcheDiaUno) {
        this.parcheDiaUno = parcheDiaUno;
    }

    @Override
    public boolean tieneAccesoAnticipado() {
        return accesoAnticipado;
    }

    @Override
    public void activarAccesoAnticipado() {
        this.accesoAnticipado = true;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        double precio = PRECIO_BASE;
        if (!parcheDiaUno) {
            precio += PRECIO_BASE * RECARGO_SIN_PARCHE;
        }
        return precio;
    }
}
