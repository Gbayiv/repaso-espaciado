package cl.ipss.repaso.model;

/**
 * Roles de la aplicación.
 * Spring Security los usa con el prefijo ROLE_ (ROLE_DOCENTE y ROLE_ESTUDIANTE).
 */
public enum Rol {
    DOCENTE("Docente"),
    ESTUDIANTE("Estudiante");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Texto amigable para mostrar en las vistas. */
    public String getEtiqueta() {
        return etiqueta;
    }
}
