# AGENTS.md: reglas para asistentes de IA

Este archivo le explica a cualquier asistente de IA (Claude, Copilot u otro) cómo está construido el proyecto y qué reglas debe respetar. Una sugerencia que rompa alguna de estas reglas no se acepta.

## El proyecto

**Repaso Espaciado**: el docente gestiona mazos de tarjetas (pregunta y respuesta) y el estudiante los repasa. El servicio calcula el próximo repaso de cada tarjeta, para cada estudiante, con el algoritmo SM-2.

## Stack fijo (no cambiar)

- Java con nivel 17 (`<java.version>17</java.version>`), Maven y **Spring Boot 3.5.16**. No migrar a Spring Boot 4.
- Spring MVC con Thymeleaf, Bootstrap 5 por CDN, Spring Data JPA (Hibernate), Bean Validation, Spring Security y MySQL.
- No agregar dependencias nuevas (tampoco Lombok) sin una justificación escrita.

## Arquitectura en capas (MVC estricto)

Flujo permitido: **Vista ⇄ Controller → Service (interfaz) → ServiceImpl → Repository → MySQL**.

| Paquete | Contiene | Regla |
|---|---|---|
| `controller` | Clases `@Controller` | Recibe la petición, valida con `@Valid`, llama a un servicio y elige la vista. Sin reglas de negocio. **Nunca inyecta repositorios.** |
| `service` | Interfaces | Declara las operaciones disponibles. |
| `service.impl` | Clases `@Service` | Reglas de negocio, `@Transactional` y conversión de entidad a DTO. |
| `repository` | Interfaces `JpaRepository` | Solo acceso a datos: consultas derivadas y `@Query` en JPQL. |
| `model` | Entidades `@Entity` y enums | Estructura de los datos. Nunca llegan a una vista. |
| `dto` | Formularios y DTOs de lectura | Lo único que reciben y muestran las vistas. |
| `exception` | Excepciones y `@ControllerAdvice` | Errores de negocio y páginas 404 y 500. |
| `config` | Seguridad y `DataLoader` | Configuración y datos de prueba. |

## Reglas obligatorias

1. Ninguna entidad se expone en una vista: los servicios devuelven DTOs.
2. Las reglas de negocio viven solo en `service.impl`. Nunca en controladores, plantillas ni JavaScript.
3. Todo listado recibe un `Pageable` y devuelve un `Page`.
4. Sin consultas N+1: las relaciones `@ManyToOne` usan `fetch = FetchType.LAZY`, y los datos relacionados se cargan con proyecciones JPQL a DTO, `JOIN FETCH` o `@EntityGraph`. Se revisa el log de SQL.
5. Prohibido el SQL nativo (`nativeQuery = true`).
6. Después de cada POST exitoso: mensaje flash con `RedirectAttributes` y redirección (patrón Post-Redirect-Get). Si el formulario tiene errores, se vuelve a mostrar la misma vista con lo que el usuario escribió.
7. Un error de negocio lanza `ReglaNegocioException`. Un recurso inexistente o ajeno lanza `RecursoNoEncontradoException`, que responde 404.
8. Seguridad: contraseñas con BCrypt, `/mazos/**` solo para DOCENTE, `/estudio/**` solo para ESTUDIANTE y CSRF activo (los formularios usan `th:action`).
9. Cero credenciales en el código: todo secreto se lee desde variables de entorno (`DB_PASSWORD`, `DEMO_PASSWORD`).
10. Nada de código muerto, comentado o sin usar.

## Convenciones de nombres

- Código, comentarios y mensajes en español.
- Clases en PascalCase. Métodos y variables en camelCase, con verbos claros: `crear`, `listar`, `obtenerDetalle`, `eliminar`.
- Cada servicio es una interfaz (`MazoService`) con su implementación (`MazoServiceImpl`).
- Los formularios terminan en `Form` y son clases con getters y setters, porque Thymeleaf los rellena. Los DTOs de solo lectura son `record`.
- Las plantillas siguen el patrón `templates/<módulo>/<acción>.html`, por ejemplo `mazos/lista.html`.
- Cada controlador y servicio público lleva Javadoc.

## Rutas

| URL | Método | Controlador | Vista o resultado | Rol |
|---|---|---|---|---|
| `/login` | GET | `AuthController` | `auth/login` | Público |
| `/registro` | GET, POST | `AuthController` | `auth/registro` | Público |
| `/` | GET | `AuthController` | Redirige a `/mazos` o `/estudio` | Autenticado |
| `/mazos` | GET | `MazoController` | `mazos/lista` | DOCENTE |
| `/mazos/nuevo` | GET, POST | `MazoController` | `mazos/formulario` | DOCENTE |
| `/mazos/{id}` | GET | `MazoController` | `mazos/detalle` | DOCENTE |
| `/mazos/{id}/editar` | GET, POST | `MazoController` | `mazos/formulario` | DOCENTE |
| `/mazos/{id}/eliminar` | GET, POST | `MazoController` | `mazos/eliminar` | DOCENTE |
| `/mazos/{id}/tarjetas` | POST | `MazoController` | Redirige al detalle | DOCENTE |
| `/mazos/{id}/tarjetas/{tarjetaId}/eliminar` | POST | `MazoController` | Redirige al detalle | DOCENTE |
| `/mazos/{id}/ia` | POST | `MazoController` | Redirige al detalle (o lo muestra con el error) | DOCENTE |
| `/estudio` | GET | `EstudioController` | `estudio/lista` | ESTUDIANTE |
| `/estudio/mazos/{id}/repaso` | GET, POST | `EstudioController` | `estudio/repaso` | ESTUDIANTE |

El inicio de sesión (POST `/login`) y el cierre de sesión (POST `/logout`) los procesa Spring Security.

## Reglas de pruebas

- Antes de cada entrega se ejecutan a mano los 10 casos de la pauta (sección 4.4), desde una instalación limpia y siguiendo el README.
- El algoritmo SM-2 es un método estático (`RepasoServiceImpl.aplicarSm2`) para poder probarlo sin base de datos. Sus pruebas unitarias con JUnit 5 quedan planificadas para la Parte 2, junto con la cobertura de JaCoCo.
- `mvnw verify` debe terminar sin errores antes de etiquetar una entrega.

## Inteligencia artificial

- La IA se usa a través de `AsistenteIaService`; la implementación `GeminiAsistenteIaService` llama a la API REST de Gemini con `RestClient` (sin dependencias extra).
- La clave se lee de la variable de entorno `GEMINI_API_KEY`. Si la IA falla, se lanza `ReglaNegocioException` con un mensaje claro y la aplicación sigue funcionando.
- Las tarjetas que propone la IA se guardan en el mazo, y el docente las revisa y quita las que no sirvan.

## Commits

Conventional Commits en español: `feat:`, `fix:`, `docs:`, `refactor:`, `test:` y `chore:`. Un commit por cada cambio pequeño y coherente.

## Uso de IA

Todo uso relevante de IA se registra en la bitácora del informe: fecha, herramienta y modelo, objetivo, prompt resumido, qué se aceptó, qué se corrigió y por qué. La autora debe poder explicar cada línea del código entregado.
