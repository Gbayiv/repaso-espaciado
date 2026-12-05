package cl.ipss.repaso.controller;

import cl.ipss.repaso.dto.GenerarIaForm;
import cl.ipss.repaso.dto.MazoForm;
import cl.ipss.repaso.dto.TarjetaForm;
import cl.ipss.repaso.exception.ReglaNegocioException;
import cl.ipss.repaso.model.EstadoMazo;
import cl.ipss.repaso.service.MazoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Controlador del docente: CRUD de mazos, tarjetas y generación de tarjetas con IA.
 * Es "delgado": recibe la petición, llama al servicio y elige la vista. Las reglas viven en MazoService.
 */
@Controller
@RequestMapping("/mazos")
public class MazoController {

    private static final int TAMANO_PAGINA = 5;

    private final MazoService mazoService;

    public MazoController(MazoService mazoService) {
        this.mazoService = mazoService;
    }

    /** Listado paginado con búsqueda, filtro por estado y orden. */
    @GetMapping
    public String listar(@RequestParam(required = false) String texto,
                         @RequestParam(required = false) EstadoMazo estado,
                         @RequestParam(defaultValue = "recientes") String orden,
                         @RequestParam(defaultValue = "0") int page,
                         Principal principal, Model model) {
        Sort sort = "titulo".equals(orden)
                ? Sort.by("titulo").ascending()
                : Sort.by("actualizadoEn").descending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), TAMANO_PAGINA, sort);
        model.addAttribute("pagina", mazoService.listarDelDocente(principal.getName(), texto, estado, pageable));
        model.addAttribute("texto", texto);
        model.addAttribute("estado", estado);
        model.addAttribute("orden", orden);
        model.addAttribute("estados", EstadoMazo.values());
        return "mazos/lista";
    }

    @GetMapping("/nuevo")
    public String formularioCrear(Model model) {
        model.addAttribute("form", new MazoForm());
        prepararFormulario(model, "Crear mazo", "/mazos/nuevo");
        return "mazos/formulario";
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("form") MazoForm form, BindingResult resultado,
                        Principal principal, Model model, RedirectAttributes flash) {
        if (!resultado.hasErrors()) {
            try {
                Long id = mazoService.crear(form, principal.getName());
                flash.addFlashAttribute("exito", "Mazo creado. Ahora agrégale tarjetas.");
                return "redirect:/mazos/" + id;
            } catch (ReglaNegocioException ex) {
                ex.aplicarA(resultado);
            }
        }
        prepararFormulario(model, "Crear mazo", "/mazos/nuevo");
        return "mazos/formulario";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("mazo", mazoService.obtenerDetalle(id, principal.getName()));
        model.addAttribute("tarjetaForm", new TarjetaForm());
        model.addAttribute("iaForm", new GenerarIaForm());
        return "mazos/detalle";
    }

    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("form", mazoService.obtenerFormulario(id, principal.getName()));
        prepararFormulario(model, "Editar mazo", "/mazos/" + id + "/editar");
        return "mazos/formulario";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") MazoForm form,
                             BindingResult resultado, Principal principal, Model model,
                             RedirectAttributes flash) {
        if (!resultado.hasErrors()) {
            try {
                mazoService.actualizar(id, form, principal.getName());
                flash.addFlashAttribute("exito", "Mazo actualizado.");
                return "redirect:/mazos/" + id;
            } catch (ReglaNegocioException ex) {
                ex.aplicarA(resultado);
            }
        }
        prepararFormulario(model, "Editar mazo", "/mazos/" + id + "/editar");
        return "mazos/formulario";
    }

    /** Pantalla de confirmación antes de eliminar. */
    @GetMapping("/{id}/eliminar")
    public String confirmarEliminar(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("mazo", mazoService.obtenerDetalle(id, principal.getName()));
        return "mazos/eliminar";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        mazoService.eliminar(id, principal.getName());
        flash.addFlashAttribute("exito", "Mazo eliminado.");
        return "redirect:/mazos";
    }

    @PostMapping("/{id}/tarjetas")
    public String agregarTarjeta(@PathVariable Long id, @Valid @ModelAttribute("tarjetaForm") TarjetaForm form,
                                 BindingResult resultado, Principal principal, Model model,
                                 RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            model.addAttribute("mazo", mazoService.obtenerDetalle(id, principal.getName()));
            model.addAttribute("iaForm", new GenerarIaForm());
            return "mazos/detalle";
        }
        mazoService.agregarTarjeta(id, form, principal.getName());
        flash.addFlashAttribute("exito", "Tarjeta agregada.");
        return "redirect:/mazos/" + id;
    }

    @PostMapping("/{id}/tarjetas/{tarjetaId}/eliminar")
    public String eliminarTarjeta(@PathVariable Long id, @PathVariable Long tarjetaId,
                                  Principal principal, RedirectAttributes flash) {
        try {
            mazoService.eliminarTarjeta(id, tarjetaId, principal.getName());
            flash.addFlashAttribute("exito", "Tarjeta eliminada.");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mazos/" + id;
    }

    /** Genera tarjetas con IA. Si la IA falla, vuelve al detalle con el mensaje y sin perder el texto. */
    @PostMapping("/{id}/ia")
    public String generarConIa(@PathVariable Long id, @Valid @ModelAttribute("iaForm") GenerarIaForm form,
                               BindingResult resultado, Principal principal, Model model,
                               RedirectAttributes flash) {
        if (!resultado.hasErrors()) {
            try {
                int cantidad = mazoService.generarTarjetasConIa(id, form, principal.getName());
                flash.addFlashAttribute("exito",
                        "La IA agregó " + cantidad + " tarjetas. Revísalas y quita las que no sirvan.");
                return "redirect:/mazos/" + id;
            } catch (ReglaNegocioException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("mazo", mazoService.obtenerDetalle(id, principal.getName()));
        model.addAttribute("tarjetaForm", new TarjetaForm());
        return "mazos/detalle";
    }

    private void prepararFormulario(Model model, String titulo, String accion) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("accion", accion);
        model.addAttribute("estados", EstadoMazo.values());
    }
}
