package cl.ipss.repaso.model;

/**
 * Autoevaluación del estudiante después de ver la respuesta de una tarjeta.
 * La "calidad" es el número de 0 a 5 que usa el algoritmo SM-2:
 * menos de 3 significa que no la recordó.
 */
public enum Calificacion {
    OTRA_VEZ(1, "Otra vez"),
    DIFICIL(3, "Difícil"),
    BIEN(4, "Bien"),
    FACIL(5, "Fácil");

    private final int calidad;
    private final String etiqueta;

    Calificacion(int calidad, String etiqueta) {
        this.calidad = calidad;
        this.etiqueta = etiqueta;
    }

    public int getCalidad() {
        return calidad;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
