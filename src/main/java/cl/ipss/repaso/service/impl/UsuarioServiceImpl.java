package cl.ipss.repaso.service.impl;

import cl.ipss.repaso.dto.RegistroForm;
import cl.ipss.repaso.exception.ReglaNegocioException;
import cl.ipss.repaso.model.Usuario;
import cl.ipss.repaso.repository.UsuarioRepository;
import cl.ipss.repaso.service.UsuarioService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro de usuarios y carga de usuarios para el inicio de sesión.
 * Implementa UserDetailsService: Spring Security lo usa para validar el correo y la contraseña.
 */
@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService, UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Regla de negocio: no puede haber dos cuentas con el mismo correo. */
    @Override
    public void registrar(RegistroForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ReglaNegocioException("email", "Ya existe una cuenta con ese correo.");
        }
        Usuario usuario = new Usuario(form.getNombre().trim(), email,
                passwordEncoder.encode(form.getPassword()), form.getRol());
        usuarioRepository.save(usuario);
    }

    /** Spring Security llama a este método al iniciar sesión. */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(usuario.getEmail())
                .password(usuario.getPassword())
                .roles(usuario.getRol().name())
                .build();
    }
}
