package cl.ipss.repaso.repository;

import cl.ipss.repaso.dto.MazoResumen;
import cl.ipss.repaso.model.EstadoMazo;
import cl.ipss.repaso.model.Mazo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Acceso a datos de mazos: consultas derivadas (por nombre de método) y consultas JPQL.
 */
public interface MazoRepository extends JpaRepository<Mazo, Long> {

    /** Busca un mazo solo si pertenece al docente indicado. */
    Optional<Mazo> findByIdAndAutorEmail(Long id, String email);

    Optional<Mazo> findByIdAndEstado(Long id, EstadoMazo estado);

    boolean existsByAutorEmailAndTituloIgnoreCase(String email, String titulo);

    boolean existsByAutorEmailAndTituloIgnoreCaseAndIdNot(String email, String titulo, Long id);

    /**
     * JPQL 1: listado paginado de los mazos de un docente, con búsqueda y filtro por estado.
     * Devuelve directamente DTOs y cuenta las tarjetas en la MISMA consulta (sin N+1).
     */
    @Query(value = """
            SELECT new cl.ipss.repaso.dto.MazoResumen(
                   m.id, m.titulo, m.ramo, m.estado, COUNT(t), a.nombre, m.actualizadoEn)
            FROM Mazo m JOIN m.autor a LEFT JOIN m.tarjetas t
            WHERE a.email = :email
              AND (:texto IS NULL
                   OR LOWER(m.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(m.ramo) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:estado IS NULL OR m.estado = :estado)
            GROUP BY m.id, m.titulo, m.ramo, m.estado, a.nombre, m.actualizadoEn
            """,
            countQuery = """
            SELECT COUNT(m) FROM Mazo m JOIN m.autor a
            WHERE a.email = :email
              AND (:texto IS NULL
                   OR LOWER(m.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(m.ramo) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:estado IS NULL OR m.estado = :estado)
            """)
    Page<MazoResumen> buscarDelAutor(@Param("email") String email,
                                     @Param("texto") String texto,
                                     @Param("estado") EstadoMazo estado,
                                     Pageable pageable);

    /** JPQL 2: listado paginado de mazos en un estado (el estudiante solo ve los publicados). */
    @Query(value = """
            SELECT new cl.ipss.repaso.dto.MazoResumen(
                   m.id, m.titulo, m.ramo, m.estado, COUNT(t), a.nombre, m.actualizadoEn)
            FROM Mazo m JOIN m.autor a LEFT JOIN m.tarjetas t
            WHERE m.estado = :estado
              AND (:texto IS NULL
                   OR LOWER(m.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(m.ramo) LIKE LOWER(CONCAT('%', :texto, '%')))
            GROUP BY m.id, m.titulo, m.ramo, m.estado, a.nombre, m.actualizadoEn
            """,
            countQuery = """
            SELECT COUNT(m) FROM Mazo m
            WHERE m.estado = :estado
              AND (:texto IS NULL
                   OR LOWER(m.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(m.ramo) LIKE LOWER(CONCAT('%', :texto, '%')))
            """)
    Page<MazoResumen> buscarPorEstado(@Param("estado") EstadoMazo estado,
                                      @Param("texto") String texto,
                                      Pageable pageable);

    /** JPQL 3: detalle del mazo con su autor y sus tarjetas en una sola consulta (JOIN FETCH, sin N+1). */
    @Query("""
            SELECT m FROM Mazo m JOIN FETCH m.autor a LEFT JOIN FETCH m.tarjetas
            WHERE m.id = :id AND a.email = :email
            """)
    Optional<Mazo> buscarConTarjetas(@Param("id") Long id, @Param("email") String email);
}
