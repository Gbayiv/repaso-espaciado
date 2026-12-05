package cl.ipss.repaso.service.impl;

import cl.ipss.repaso.dto.SesionRepaso;
import cl.ipss.repaso.dto.TarjetaVista;
import cl.ipss.repaso.exception.RecursoNoEncontradoException;
import cl.ipss.repaso.model.Calificacion;
import cl.ipss.repaso.model.EstadoMazo;
import cl.ipss.repaso.model.Mazo;
import cl.ipss.repaso.model.Progreso;
import cl.ipss.repaso.model.Tarjeta;
import cl.ipss.repaso.model.Usuario;
import cl.ipss.repaso.repository.MazoRepository;
import cl.ipss.repaso.repository.ProgresoRepository;
import cl.ipss.repaso.repository.TarjetaRepository;
import cl.ipss.repaso.repository.UsuarioRepository;
import cl.ipss.repaso.service.RepasoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Repaso espaciado: decide qué tarjeta toca hoy y calcula el próximo repaso con el algoritmo SM-2.
 * Esta es la regla de negocio central de la innovación, y vive en el servicio (no en la vista).
 */
@Service
@Transactional
public class RepasoServiceImpl implements RepasoService {

    private final MazoRepository mazoRepository;
    private final TarjetaRepository tarjetaRepository;
    private final ProgresoRepository progresoRepository;
    private final UsuarioRepository usuarioRepository;

    public RepasoServiceImpl(MazoRepository mazoRepository, TarjetaRepository tarjetaRepository,
                             ProgresoRepository progresoRepository, UsuarioRepository usuarioRepository) {
        this.mazoRepository = mazoRepository;
        this.tarjetaRepository = tarjetaRepository;
        this.progresoRepository = progresoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public SesionRepaso obtenerSesion(Long mazoId, String email) {
        Mazo mazo = buscarPublicado(mazoId);
        Usuario estudiante = buscarUsuario(email);
        List<Tarjeta> pendientes = tarjetaRepository.buscarPendientes(mazoId, estudiante.getId(), LocalDate.now());
        if (pendientes.isEmpty()) {
            LocalDate proxima = progresoRepository.buscarProximaFecha(estudiante.getId(), mazoId);
            return new SesionRepaso(mazo.getId(), mazo.getTitulo(), null, 0, proxima);
        }
        Tarjeta actual = pendientes.get(0);
        TarjetaVista vista = new TarjetaVista(actual.getId(), actual.getPregunta(), actual.getRespuesta());
        return new SesionRepaso(mazo.getId(), mazo.getTitulo(), vista, pendientes.size(), null);
    }

    @Override
    public LocalDate registrarRespuesta(Long mazoId, Long tarjetaId, Calificacion calificacion, String email) {
        buscarPublicado(mazoId);
        Usuario estudiante = buscarUsuario(email);
        Tarjeta tarjeta = tarjetaRepository.findByIdAndMazoId(tarjetaId, mazoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La tarjeta no existe."));
        Progreso progreso = progresoRepository.findByEstudianteIdAndTarjetaId(estudiante.getId(), tarjetaId)
                .orElseGet(() -> new Progreso(estudiante, tarjeta));
        aplicarSm2(progreso, calificacion, LocalDate.now());
        progresoRepository.save(progreso);
        return progreso.getProximoRepaso();
    }

    /**
     * Algoritmo SM-2 (SuperMemo 2).
     * - Si no la recordó (calidad menor a 3): vuelve a empezar y la ve mañana.
     * - Si la recordó: el intervalo crece (1 día, luego 6 días, luego intervalo anterior x factor de facilidad)
     *   y el factor sube o baja según qué tan fácil le resultó (nunca baja de 1,3).
     */
    static void aplicarSm2(Progreso progreso, Calificacion calificacion, LocalDate hoy) {
        int calidad = calificacion.getCalidad();
        if (calidad < 3) {
            progreso.setRepeticiones(0);
            progreso.setIntervaloDias(1);
        } else {
            int intervalo = switch (progreso.getRepeticiones()) {
                case 0 -> 1;
                case 1 -> 6;
                default -> (int) Math.round(progreso.getIntervaloDias() * progreso.getFactorFacilidad());
            };
            progreso.setIntervaloDias(intervalo);
            progreso.setRepeticiones(progreso.getRepeticiones() + 1);
            double nuevoFactor = progreso.getFactorFacilidad()
                    + (0.1 - (5 - calidad) * (0.08 + (5 - calidad) * 0.02));
            progreso.setFactorFacilidad(Math.max(1.3, nuevoFactor));
        }
        progreso.setUltimoRepaso(hoy);
        progreso.setProximoRepaso(hoy.plusDays(progreso.getIntervaloDias()));
    }

    /** Regla de negocio: el estudiante solo puede repasar mazos publicados. */
    private Mazo buscarPublicado(Long mazoId) {
        return mazoRepository.findByIdAndEstado(mazoId, EstadoMazo.PUBLICADO)
                .orElseThrow(() -> new RecursoNoEncontradoException("El mazo no existe o no está publicado."));
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }
}
