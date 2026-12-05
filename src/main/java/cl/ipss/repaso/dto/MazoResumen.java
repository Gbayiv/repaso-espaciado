package cl.ipss.repaso.dto;

import cl.ipss.repaso.model.EstadoMazo;

import java.time.LocalDateTime;

/**
 * Datos de un mazo para los listados (solo lectura). Lo crea directamente la consulta JPQL.
 */
public record MazoResumen(Long id,
                          String titulo,
                          String ramo,
                          EstadoMazo estado,
                          Long cantidadTarjetas,
                          String autor,
                          LocalDateTime actualizadoEn) {
}
