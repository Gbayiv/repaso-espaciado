package cl.ipss.repaso.controller;

import cl.ipss.repaso.model.Calificacion;
import cl.ipss.repaso.service.MazoService;
import cl.ipss.repaso.service.RepasoService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Controlador del estudiante: mazos publicados y sesión de repaso espaciado.
 */
@Controller
@RequestMapping("/estudio")
public class EstudioController {

    private static final int TAMANO_PAGINA = 6;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final MazoService mazoService;
    private final RepasoService repasoService;

    public EstudioController(MazoService mazoService, RepasoService repasoService) {
        this.mazoService = mazoService;
        this.repasoService = repasoService;
    }

    /** Listado paginado de mazos publicados, con búsqueda. */
    @GetMapping
    public String listar(@RequestParam(required = false) String texto,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), TAMANO_PAGINA, Sort.by("titulo").ascending());
        model.addAttribute("pagina", mazoService.listarPublicados(texto, pageable));
        model.addAttribute("texto", texto);
        return "estudio/lista";
    }

    /** Muestra la tarjeta que le toca repasar hoy al estudiante. */
    @GetMapping("/mazos/{id}/repaso")
    public String repasar(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("sesion", repasoService.obtenerSesion(id, principal.getName()));
        model.addAttribute("calificaciones", Calificacion.values());
        return "estudio/repaso";
    }

    /** Guarda la autoevaluación y avisa cuándo volverá a ver la tarjeta (patrón Post-Redirect-Get). */
    @PostMapping("/mazos/{id}/repaso")
    public String responder(@PathVariable Long id, @RequestParam Long tarjetaId,
                            @RequestParam Calificacion calificacion, Principal principal,
                            RedirectAttributes flash) {
        LocalDate proxima = repasoService.registrarRespuesta(id, tarjetaId, calificacion, principal.getName());
        flash.addFlashAttribute("exito", "Respondiste «" + calificacion.getEtiqueta()
                + "». Volverás a ver esa tarjeta el " + proxima.format(FORMATO_FECHA) + ".");
        return "redirect:/estudio/mazos/" + id + "/repaso";
    }
}
