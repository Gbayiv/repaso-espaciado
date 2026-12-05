package cl.ipss.repaso.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad: quién puede entrar a cada ruta, inicio y cierre de sesión, y cifrado de contraseñas.
 * La protección CSRF queda activa por defecto (los formularios usan th:action).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtrosDeSeguridad(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(rutas -> rutas
                        .requestMatchers("/login", "/registro", "/error", "/error/**").permitAll()
                        .requestMatchers("/mazos/**").hasRole("DOCENTE")
                        .requestMatchers("/estudio/**").hasRole("ESTUDIANTE")
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?salir")
                        .permitAll());
        return http.build();
    }

    /** BCrypt guarda las contraseñas cifradas: ni siquiera quien vea la base de datos puede leerlas. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
