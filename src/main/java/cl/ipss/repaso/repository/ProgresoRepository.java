package cl.ipss.repaso.repository;

import cl.ipss.repaso.model.Progreso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Acceso a datos del progreso de cada estudiante con cada tarjeta.
 */
public interface ProgresoRepository extends JpaRepository<Progreso, Long> {

    Optional<Progreso> findByEstudianteIdAndTarjetaId(Long estudianteId, Long tarjetaId);

    /** Fecha más cercana en que el estudiante debe volver a repasar algo de este mazo. */
    @Query("""
            SELECT MIN(p.proximoRepaso) FROM Progreso p
            WHERE p.estudiante.id = :estudianteId AND p.tarjeta.mazo.id = :mazoId
            """)
    LocalDate buscarProximaFecha(@Param("estudianteId") Long estudianteId,
                                 @Param("mazoId") Long mazoId);
}
