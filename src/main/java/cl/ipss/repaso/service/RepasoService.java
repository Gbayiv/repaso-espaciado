package cl.ipss.repaso.service;

import cl.ipss.repaso.dto.SesionRepaso;
import cl.ipss.repaso.model.Calificacion;

import java.time.LocalDate;

/**
 * Operaciones del repaso espaciado que hace el estudiante.
 */
public interface RepasoService {

    /** Devuelve la próxima tarjeta que le toca repasar hoy al estudiante en un mazo publicado. */
    SesionRepaso obtenerSesion(Long mazoId, String email);

    /**
     * Guarda la autoevaluación del estudiante y calcula el próximo repaso con el algoritmo SM-2.
     *
     * @return la fecha en que el estudiante volverá a ver esa tarjeta
     */
    LocalDate registrarRespuesta(Long mazoId, Long tarjetaId, Calificacion calificacion, String email);
}
