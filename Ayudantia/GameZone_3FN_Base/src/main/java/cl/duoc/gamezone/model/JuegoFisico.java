package cl.duoc.gamezone.model;

/**
 * Videojuego en formato físico.
 * <p>
 * Precio: base de $29.990; si incluye más de 3 DLC, se incrementa en un 10%.
 */
public class JuegoFisico extends Videojuego {

    public static final String TIPO = "Juego Físico";
    private static final double PRECIO_BASE = 29990;
    private static final double RECARGO_DLC = 0.10;
    private static final int LIMITE_DLC = 3;

    private int dlcIncluidos;

    public JuegoFisico(String titulo, int anioLanzamiento, double tamanioGb, int dlcIncluidos) {
        super(titulo, anioLanzamiento, tamanioGb);
        setDlcIncluidos(dlcIncluidos);
    }

    public int getDlcIncluidos() {
        return dlcIncluidos;
    }

    /** @param dlcIncluidos cero o más. */
    public void setDlcIncluidos(int dlcIncluidos) {
        if (dlcIncluidos < 0) {
            throw new IllegalArgumentException("La cantidad de DLC no puede ser negativa.");
        }
        this.dlcIncluidos = dlcIncluidos;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        double precio = PRECIO_BASE;
        if (dlcIncluidos > LIMITE_DLC) {
            precio += PRECIO_BASE * RECARGO_DLC;
        }
        return precio;
    }
}
