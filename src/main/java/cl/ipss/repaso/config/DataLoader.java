package cl.ipss.repaso.config;

import cl.ipss.repaso.model.EstadoMazo;
import cl.ipss.repaso.model.Mazo;
import cl.ipss.repaso.model.Rol;
import cl.ipss.repaso.model.Usuario;
import cl.ipss.repaso.repository.MazoRepository;
import cl.ipss.repaso.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Datos de prueba para la demostración: se crean solo la primera vez (cuando no hay usuarios).
 * La contraseña de los usuarios de prueba viene de la variable de entorno DEMO_PASSWORD.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final MazoRepository mazoRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoPassword;

    public DataLoader(UsuarioRepository usuarioRepository, MazoRepository mazoRepository,
                      PasswordEncoder passwordEncoder, @Value("${app.demo.password}") String demoPassword) {
        this.usuarioRepository = usuarioRepository;
        this.mazoRepository = mazoRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        Usuario docente = usuarioRepository.save(new Usuario("Profesora Demo", "docente@demo.cl",
                passwordEncoder.encode(demoPassword), Rol.DOCENTE));
        usuarioRepository.save(new Usuario("Estudiante Demo", "estudiante@demo.cl",
                passwordEncoder.encode(demoPassword), Rol.ESTUDIANTE));

        crearMazo(docente, "SQL básico", "Base de Datos", "Consultas esenciales para el control de SQL.",
                EstadoMazo.PUBLICADO,
                "¿Qué hace la instrucción SELECT?", "Obtiene filas de una o más tablas.",
                "¿Para qué sirve WHERE?", "Filtra las filas que cumplen una condición.",
                "¿Qué es una clave primaria?", "Una columna que identifica de forma única cada fila.",
                "¿Qué hace un INNER JOIN?", "Combina filas de dos tablas que cumplen una condición en común.");
        crearMazo(docente, "Java orientado a objetos", "Programación", "Conceptos base de la POO.",
                EstadoMazo.PUBLICADO,
                "¿Qué es una clase?", "Un molde que define los atributos y métodos de los objetos.",
                "¿Qué es la herencia?", "Mecanismo por el que una clase reutiliza y extiende otra.",
                "¿Qué es el encapsulamiento?", "Ocultar los datos internos y exponerlos solo mediante métodos.");
        crearMazo(docente, "Protocolo HTTP", "Desarrollo Web", "Métodos y códigos de estado.",
                EstadoMazo.PUBLICADO,
                "¿Qué método HTTP se usa para pedir datos?", "GET.",
                "¿Para qué sirve POST?", "Para enviar datos al servidor, por ejemplo un formulario.",
                "¿Qué significa el código 404?", "Que el recurso solicitado no existe.");
        crearMazo(docente, "Git y GitHub", "Herramientas", "Control de versiones para el proyecto.",
                EstadoMazo.PUBLICADO,
                "¿Qué hace git commit?", "Guarda en el historial una versión de los cambios preparados.",
                "¿Qué es un repositorio?", "La carpeta del proyecto junto con todo su historial de versiones.",
                "¿Para qué sirve git push?", "Para subir los commits locales al repositorio remoto.");
        crearMazo(docente, "Patrón MVC", "Desarrollo Web", "Modelo, vista y controlador.",
                EstadoMazo.PUBLICADO,
                "¿Qué representa la M de MVC?", "El modelo: los datos y sus reglas.",
                "¿Qué hace el controlador?", "Recibe la petición, llama a los servicios y elige la vista.",
                "¿Qué es la vista?", "La parte que muestra la información al usuario.");
        crearMazo(docente, "Spring Data JPA", "Desarrollo Web", "Repositorios y consultas.",
                EstadoMazo.BORRADOR,
                "¿Qué es un repositorio en Spring Data?", "Una interfaz que entrega operaciones CRUD sin escribir SQL.");
        crearMazo(docente, "Seguridad web", "Desarrollo Web", "Mazo en preparación, todavía sin tarjetas.",
                EstadoMazo.BORRADOR);
    }

    /** Crea un mazo con sus tarjetas: recibe pares pregunta, respuesta, pregunta, respuesta... */
    private void crearMazo(Usuario autor, String titulo, String ramo, String descripcion,
                           EstadoMazo estado, String... preguntasYRespuestas) {
        Mazo mazo = new Mazo(titulo, ramo, descripcion, estado, autor);
        for (int i = 0; i + 1 < preguntasYRespuestas.length; i += 2) {
            mazo.agregarTarjeta(preguntasYRespuestas[i], preguntasYRespuestas[i + 1]);
        }
        mazoRepository.save(mazo);
    }
}
