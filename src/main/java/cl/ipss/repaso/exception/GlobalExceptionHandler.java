package cl.ipss.repaso.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Manejo global de errores: cualquier error de cualquier controlador termina aquí
 * y se muestra con una página propia (404 o 500) en vez de un error técnico.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Direcciones o recursos que no existen: página 404 propia. */
    @ExceptionHandler({RecursoNoEncontradoException.class, NoResourceFoundException.class,
            MethodArgumentTypeMismatchException.class, HttpRequestMethodNotSupportedException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado() {
        return "error/404";
    }

    /** Cualquier otro error inesperado: se registra en la consola y se muestra la página 500 propia. */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String errorInesperado(Exception ex) {
        log.error("Error inesperado", ex);
        return "error/500";
    }
}
