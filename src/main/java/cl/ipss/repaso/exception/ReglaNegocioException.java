package cl.ipss.repaso.exception;

import org.springframework.validation.BindingResult;

/**
 * Se lanza cuando una regla de negocio impide una acción (por ejemplo, un título duplicado).
 * Puede indicar el campo del formulario donde debe mostrarse el mensaje.
 */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;

    public ReglaNegocioException(String mensaje) {
        this(null, mensaje);
    }

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }

    /** Muestra el mensaje junto al campo del formulario (o arriba del formulario si no hay campo). */
    public void aplicarA(BindingResult resultado) {
        if (campo != null) {
            resultado.rejectValue(campo, "regla", getMessage());
        } else {
            resultado.reject("regla", getMessage());
        }
    }
}
