package cl.duoc.gamezone.model;

/**
 * Videojuego del catálogo de GameZone.
 * Reúne los datos comunes y delega en cada tipo el cálculo del precio.
 */
public abstract class Videojuego {

    private static final int ANIO_MINIMO = 1990;
    private static final int ANIO_MAXIMO = 2026;

    /** Identificador asignado por la base de datos; 0 mientras no está almacenado. */
    private int id;
    private String titulo;
    private int anioLanzamiento;
    private double tamanioGb;

    protected Videojuego(String titulo, int anioLanzamiento, double tamanioGb) {
        setTitulo(titulo);
        setAnioLanzamiento(anioLanzamiento);
        setTamanioGb(tamanioGb);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    /** @param titulo no puede ser nulo ni vacío. */
    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    /** @param anioLanzamiento entre 1990 y 2026. */
    public void setAnioLanzamiento(int anioLanzamiento) {
        if (anioLanzamiento < ANIO_MINIMO || anioLanzamiento > ANIO_MAXIMO) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 1990 y 2026.");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public double getTamanioGb() {
        return tamanioGb;
    }

    /** @param tamanioGb mayor que cero. */
    public void setTamanioGb(double tamanioGb) {
        if (!(tamanioGb > 0)) {
            throw new IllegalArgumentException("El tamaño debe ser mayor que cero.");
        }
        this.tamanioGb = tamanioGb;
    }

    /** @return nombre del tipo, tal como se muestra en la ventana. */
    public abstract String getTipo();

    /** @return precio en pesos, según las reglas de cada tipo. */
    public abstract double calcularPrecio();
}
