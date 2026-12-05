package cl.ipss.repaso.repository;

import cl.ipss.repaso.model.Tarjeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de tarjetas.
 */
public interface TarjetaRepository extends JpaRepository<Tarjeta, Long> {

    Optional<Tarjeta> findByIdAndMazoId(Long id, Long mazoId);

    long countByMazoId(Long mazoId);

    /**
     * Tarjetas que le tocan HOY a un estudiante en un mazo: las que nunca ha visto
     * y las que tienen su próximo repaso para hoy o antes.
     */
    @Query("""
            SELECT t FROM Tarjeta t
            WHERE t.mazo.id = :mazoId
              AND NOT EXISTS (
                  SELECT p.id FROM Progreso p
                  WHERE p.tarjeta = t
                    AND p.estudiante.id = :estudianteId
                    AND p.proximoRepaso > :hoy)
            ORDER BY t.id
            """)
    List<Tarjeta> buscarPendientes(@Param("mazoId") Long mazoId,
                                   @Param("estudianteId") Long estudianteId,
                                   @Param("hoy") LocalDate hoy);
}
