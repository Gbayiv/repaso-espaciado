package cl.ipss.repaso.service.impl;

import cl.ipss.repaso.dto.GenerarIaForm;
import cl.ipss.repaso.dto.MazoDetalle;
import cl.ipss.repaso.dto.MazoForm;
import cl.ipss.repaso.dto.MazoResumen;
import cl.ipss.repaso.dto.TarjetaForm;
import cl.ipss.repaso.dto.TarjetaVista;
import cl.ipss.repaso.exception.RecursoNoEncontradoException;
import cl.ipss.repaso.exception.ReglaNegocioException;
import cl.ipss.repaso.model.EstadoMazo;
import cl.ipss.repaso.model.Mazo;
import cl.ipss.repaso.model.Tarjeta;
import cl.ipss.repaso.model.Usuario;
import cl.ipss.repaso.repository.MazoRepository;
import cl.ipss.repaso.repository.TarjetaRepository;
import cl.ipss.repaso.repository.UsuarioRepository;
import cl.ipss.repaso.service.AsistenteIaService;
import cl.ipss.repaso.service.MazoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Reglas de negocio de mazos y tarjetas:
 * títulos sin duplicar por docente, no publicar mazos vacíos
 * y cada docente solo ve y modifica sus propios mazos.
 */
@Service
@Transactional
public class MazoServiceImpl implements MazoService {

    private final MazoRepository mazoRepository;
    private final TarjetaRepository tarjetaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AsistenteIaService asistenteIa;

    public MazoServiceImpl(MazoRepository mazoRepository, TarjetaRepository tarjetaRepository,
                           UsuarioRepository usuarioRepository, AsistenteIaService asistenteIa) {
        this.mazoRepository = mazoRepository;
        this.tarjetaRepository = tarjetaRepository;
        this.usuarioRepository = usuarioRepository;
        this.asistenteIa = asistenteIa;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MazoResumen> listarDelDocente(String email, String texto, EstadoMazo estado, Pageable pageable) {
        return mazoRepository.buscarDelAutor(email, limpiar(texto), estado, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public MazoDetalle obtenerDetalle(Long id, String email) {
        Mazo mazo = mazoRepository.buscarConTarjetas(id, email)
                .orElseThrow(() -> new RecursoNoEncontradoException("El mazo no existe o no te pertenece."));
        List<TarjetaVista> tarjetas = mazo.getTarjetas().stream()
                .map(t -> new TarjetaVista(t.getId(), t.getPregunta(), t.getRespuesta()))
                .toList();
        return new MazoDetalle(mazo.getId(), mazo.getTitulo(), mazo.getRamo(), mazo.getDescripcion(),
                mazo.getEstado(), mazo.getAutor().getNombre(), mazo.getCreadoEn(), mazo.getActualizadoEn(),
                tarjetas);
    }

    @Override
    @Transactional(readOnly = true)
    public MazoForm obtenerFormulario(Long id, String email) {
        Mazo mazo = buscarPropio(id, email);
        MazoForm form = new MazoForm();
        form.setTitulo(mazo.getTitulo());
        form.setRamo(mazo.getRamo());
        form.setDescripcion(mazo.getDescripcion());
        form.setEstado(mazo.getEstado());
        return form;
    }

    @Override
    public Long crear(MazoForm form, String email) {
        String titulo = form.getTitulo().trim();
        if (mazoRepository.existsByAutorEmailAndTituloIgnoreCase(email, titulo)) {
            throw new ReglaNegocioException("titulo", "Ya tienes un mazo con ese título.");
        }
        if (form.getEstado() == EstadoMazo.PUBLICADO) {
            throw new ReglaNegocioException("estado",
                    "Un mazo nuevo no tiene tarjetas: guárdalo como borrador, agrégale tarjetas y luego publícalo.");
        }
        Usuario autor = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
        Mazo mazo = new Mazo(titulo, form.getRamo().trim(), limpiar(form.getDescripcion()), form.getEstado(), autor);
        return mazoRepository.save(mazo).getId();
    }

    @Override
    public void actualizar(Long id, MazoForm form, String email) {
        Mazo mazo = buscarPropio(id, email);
        String titulo = form.getTitulo().trim();
        if (mazoRepository.existsByAutorEmailAndTituloIgnoreCaseAndIdNot(email, titulo, id)) {
            throw new ReglaNegocioException("titulo", "Ya tienes otro mazo con ese título.");
        }
        if (form.getEstado() == EstadoMazo.PUBLICADO && tarjetaRepository.countByMazoId(id) == 0) {
            throw new ReglaNegocioException("estado", "No puedes publicar un mazo sin tarjetas.");
        }
        mazo.setTitulo(titulo);
        mazo.setRamo(form.getRamo().trim());
        mazo.setDescripcion(limpiar(form.getDescripcion()));
        mazo.setEstado(form.getEstado());
    }

    @Override
    public void eliminar(Long id, String email) {
        mazoRepository.delete(buscarPropio(id, email));
    }

    @Override
    public void agregarTarjeta(Long mazoId, TarjetaForm form, String email) {
        Mazo mazo = buscarPropio(mazoId, email);
        tarjetaRepository.save(new Tarjeta(mazo, form.getPregunta().trim(), form.getRespuesta().trim()));
    }

    @Override
    public void eliminarTarjeta(Long mazoId, Long tarjetaId, String email) {
        Mazo mazo = buscarPropio(mazoId, email);
        Tarjeta tarjeta = tarjetaRepository.findByIdAndMazoId(tarjetaId, mazoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La tarjeta no existe."));
        if (mazo.getEstado() == EstadoMazo.PUBLICADO && tarjetaRepository.countByMazoId(mazoId) <= 1) {
            throw new ReglaNegocioException(
                    "No puedes quitar la última tarjeta de un mazo publicado. Pásalo a borrador primero.");
        }
        tarjetaRepository.delete(tarjeta);
    }

    @Override
    public int generarTarjetasConIa(Long mazoId, GenerarIaForm form, String email) {
        Mazo mazo = buscarPropio(mazoId, email);
        List<TarjetaForm> sugeridas = asistenteIa.generarTarjetas(form.getTexto().trim(), form.getCantidad());
        for (TarjetaForm sugerida : sugeridas) {
            tarjetaRepository.save(new Tarjeta(mazo, sugerida.getPregunta(), sugerida.getRespuesta()));
        }
        return sugeridas.size();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MazoResumen> listarPublicados(String texto, Pageable pageable) {
        return mazoRepository.buscarPorEstado(EstadoMazo.PUBLICADO, limpiar(texto), pageable);
    }

    /** Regla de negocio: un docente solo puede ver y modificar sus propios mazos. */
    private Mazo buscarPropio(Long id, String email) {
        return mazoRepository.findByIdAndAutorEmail(id, email)
                .orElseThrow(() -> new RecursoNoEncontradoException("El mazo no existe o no te pertenece."));
    }

    /** Convierte un texto vacío en null y quita espacios sobrantes. */
    private static String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
