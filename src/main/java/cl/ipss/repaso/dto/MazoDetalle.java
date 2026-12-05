package cl.ipss.repaso.dto;

import cl.ipss.repaso.model.EstadoMazo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Toda la información de un mazo para la vista de detalle (solo lectura).
 */
public record MazoDetalle(Long id,
                          String titulo,
                          String ramo,
                          String descripcion,
                          EstadoMazo estado,
                          String autor,
                          LocalDateTime creadoEn,
                          LocalDateTime actualizadoEn,
                          List<TarjetaVista> tarjetas) {
}
