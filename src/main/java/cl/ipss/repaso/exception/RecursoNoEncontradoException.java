package cl.ipss.repaso.exception;

/**
 * Se lanza cuando algo no existe o no pertenece al usuario. Se muestra como página 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
