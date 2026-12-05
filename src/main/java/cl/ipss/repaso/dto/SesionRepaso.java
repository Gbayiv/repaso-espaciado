package cl.ipss.repaso.dto;

import java.time.LocalDate;

/**
 * Estado de la sesión de repaso de un estudiante en un mazo.
 * Si "tarjeta" es null, ya no le quedan tarjetas para hoy.
 */
public record SesionRepaso(Long mazoId,
                           String mazoTitulo,
                           TarjetaVista tarjeta,
                           int pendientes,
                           LocalDate proximaFecha) {
}
