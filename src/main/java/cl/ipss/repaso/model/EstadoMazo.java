package cl.ipss.repaso.model;

/**
 * Estado de un mazo. Solo los mazos PUBLICADOS son visibles para los estudiantes.
 */
public enum EstadoMazo {
    BORRADOR("Borrador", "text-bg-secondary"),
    PUBLICADO("Publicado", "text-bg-success");

    private final String etiqueta;
    private final String color;

    EstadoMazo(String etiqueta, String color) {
        this.etiqueta = etiqueta;
        this.color = color;
    }

    /** Texto amigable para mostrar en las vistas. */
    public String getEtiqueta() {
        return etiqueta;
    }

    /** Clase de Bootstrap para pintar la etiqueta del estado. */
    public String getColor() {
        return color;
    }
}
