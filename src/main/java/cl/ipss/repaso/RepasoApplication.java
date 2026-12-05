package cl.ipss.repaso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación "Repaso Espaciado".
 * <p>
 * {@code @SpringBootApplication} activa la configuración automática de Spring Boot
 * y registra todos los componentes (controladores, servicios, repositorios y
 * configuración) que estén dentro de este paquete y sus subpaquetes.
 */
@SpringBootApplication
public class RepasoApplication {

    /**
     * Arranca el servidor web embebido (Tomcat) en http://localhost:8080.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        SpringApplication.run(RepasoApplication.class, args);
    }
}
