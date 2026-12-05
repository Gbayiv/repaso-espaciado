package cl.ipss.repaso.service;

import cl.ipss.repaso.dto.GenerarIaForm;
import cl.ipss.repaso.dto.MazoDetalle;
import cl.ipss.repaso.dto.MazoForm;
import cl.ipss.repaso.dto.MazoResumen;
import cl.ipss.repaso.dto.TarjetaForm;
import cl.ipss.repaso.model.EstadoMazo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Operaciones del módulo de innovación: CRUD de mazos y tarjetas.
 * Todas las reglas de negocio de los mazos viven en la implementación de esta interfaz.
 */
public interface MazoService {

    /** Listado paginado de los mazos del docente, con búsqueda por texto y filtro por estado. */
    Page<MazoResumen> listarDelDocente(String email, String texto, EstadoMazo estado, Pageable pageable);

    /** Detalle completo de un mazo del docente (con sus tarjetas). */
    MazoDetalle obtenerDetalle(Long id, String email);

    /** Datos actuales del mazo para rellenar el formulario de edición. */
    MazoForm obtenerFormulario(Long id, String email);

    /** Crea un mazo y devuelve su id. */
    Long crear(MazoForm form, String email);

    void actualizar(Long id, MazoForm form, String email);

    void eliminar(Long id, String email);

    void agregarTarjeta(Long mazoId, TarjetaForm form, String email);

    void eliminarTarjeta(Long mazoId, Long tarjetaId, String email);

    /** Pide a la IA tarjetas a partir de un texto, las guarda en el mazo y devuelve cuántas agregó. */
    int generarTarjetasConIa(Long mazoId, GenerarIaForm form, String email);

    /** Listado paginado de mazos publicados (lo que ve el estudiante). */
    Page<MazoResumen> listarPublicados(String texto, Pageable pageable);
}
