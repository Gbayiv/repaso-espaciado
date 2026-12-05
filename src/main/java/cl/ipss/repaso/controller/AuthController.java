package cl.ipss.repaso.controller;

import cl.ipss.repaso.dto.RegistroForm;
import cl.ipss.repaso.exception.ReglaNegocioException;
import cl.ipss.repaso.model.Rol;
import cl.ipss.repaso.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador de inicio, inicio de sesión y registro.
 * El POST de /login y el de /logout los procesa Spring Security.
 */
@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /** Envía a cada usuario al panel de su rol. */
    @GetMapping("/")
    public String inicio(Authentication autenticacion) {
        boolean esDocente = autenticacion.getAuthorities().stream()
                .anyMatch(permiso -> permiso.getAuthority().equals("ROLE_DOCENTE"));
        return esDocente ? "redirect:/mazos" : "redirect:/estudio";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/registro")
    public String formularioRegistro(Model model) {
        model.addAttribute("form", new RegistroForm());
        model.addAttribute("roles", Rol.values());
        return "auth/registro";
    }

    /** Si hay errores, vuelve al formulario con lo escrito; si todo está bien, redirige al login. */
    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("form") RegistroForm form, BindingResult resultado,
                            Model model, RedirectAttributes flash) {
        if (!resultado.hasErrors()) {
            try {
                usuarioService.registrar(form);
                flash.addFlashAttribute("exito", "Cuenta creada. Ya puedes iniciar sesión.");
                return "redirect:/login";
            } catch (ReglaNegocioException ex) {
                ex.aplicarA(resultado);
            }
        }
        model.addAttribute("roles", Rol.values());
        return "auth/registro";
    }
}
