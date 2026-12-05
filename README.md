# Repaso Espaciado

Aplicación web para estudiar con **repaso espaciado**. El docente crea mazos de tarjetas (pregunta y respuesta) para su ramo, a mano o **con ayuda de inteligencia artificial** (Gemini), y el estudiante los repasa. Después de cada tarjeta, el estudiante indica qué tan bien la recordó y el sistema calcula **cuándo debe volver a verla** (algoritmo SM-2), para repasar justo antes de olvidarla.

> La IA crea las tarjetas y el algoritmo decide cuándo repasarlas.

Proyecto EdTech · Desarrollo de Software Web II · Evaluación Unidad 2 (Parte 1) · Trabajo individual.

## Tecnologías

- Java 17 o superior (probado con JDK 21) y Maven (incluido mediante Maven Wrapper).
- Spring Boot 3.5.16: Spring MVC, Spring Data JPA, Bean Validation y Spring Security.
- Thymeleaf y Bootstrap 5 (por CDN), con diseño mobile-first.
- MySQL 8.

## Requisitos

1. JDK 17 o superior (compruébalo con `java -version`).
2. MySQL encendido en `localhost:3306`. La base `repaso_espaciado` se crea sola al iniciar.
3. No hace falta instalar Maven: el proyecto trae `mvnw` y `mvnw.cmd`.

## Variables de entorno

Ninguna contraseña está escrita en el código. La aplicación las lee desde el entorno:

| Variable | ¿Obligatoria? | Para qué sirve | Si no se define |
|---|---|---|---|
| `DEMO_PASSWORD` | **Sí** | Contraseña de los usuarios de prueba | La aplicación no arranca y lo avisa |
| `DB_PASSWORD` | Si tu MySQL tiene contraseña | Contraseña de MySQL | Se usa una contraseña vacía |
| `DB_USERNAME` | No | Usuario de MySQL | `root` |
| `DB_URL` | No | Dirección de MySQL, si no está en `localhost:3306` | Base local `repaso_espaciado` |
| `GEMINI_API_KEY` | Para usar la IA | Clave gratuita de Google AI Studio | La app funciona, pero el botón de IA avisa que falta la clave |
| `GEMINI_MODEL` | No | Modelo de Gemini a usar | `gemini-flash-latest` |

## Ejecutar (menos de 5 minutos)

**Windows (PowerShell)**, desde la carpeta del proyecto:

```powershell
$env:DB_PASSWORD="tu-clave-de-mysql"
$env:DEMO_PASSWORD="elige-una-clave"
$env:GEMINI_API_KEY="tu-clave-de-gemini"
.\mvnw.cmd spring-boot:run
```

**macOS o Linux:**

```bash
export DB_PASSWORD="tu-clave-de-mysql"
export DEMO_PASSWORD="elige-una-clave"
export GEMINI_API_KEY="tu-clave-de-gemini"
./mvnw spring-boot:run
```

Si tu MySQL no tiene contraseña (por ejemplo, el de XAMPP), omite `DB_PASSWORD`.

Cuando la consola muestre `Started RepasoApplication`, abre **http://localhost:8080**.

## Usuarios de prueba

Se crean automáticamente la primera vez que arranca la aplicación, junto con mazos de ejemplo:

| Rol | Correo | Contraseña |
|---|---|---|
| Docente | `docente@demo.cl` | el valor que diste a `DEMO_PASSWORD` |
| Estudiante | `estudiante@demo.cl` | el valor que diste a `DEMO_PASSWORD` |

También puedes crear cuentas nuevas en **Registrarse**, eligiendo el rol.

## Qué hace cada rol

- **Docente:** crea, ve, edita y elimina sus mazos (con confirmación antes de eliminar). Busca, filtra por estado, ordena y pagina su listado. Agrega y quita tarjetas, o pega sus apuntes y genera tarjetas con IA.
- **Estudiante:** ve los mazos publicados y los repasa tarjeta por tarjeta, calificando cada una con *Otra vez*, *Difícil*, *Bien* o *Fácil*.

## Reglas de negocio

1. Un docente no puede tener dos mazos con el mismo título.
2. Un mazo solo se puede publicar si tiene al menos una tarjeta, y a un mazo publicado no se le puede quitar su última tarjeta.
3. El estudiante solo ve mazos publicados: los borradores son invisibles para él.
4. Cada docente solo ve y modifica sus propios mazos.
5. Próximo repaso (SM-2): si el estudiante no recordó la tarjeta, vuelve a verla mañana. Si la recordó, el intervalo crece (1 día, luego 6 días y después se multiplica por un "factor de facilidad" que sube o baja según su calificación).

## Estructura del proyecto

```
repaso-espaciado/
├── pom.xml                  Dependencias y versión de Spring Boot
├── mvnw, mvnw.cmd, .mvn/    Maven Wrapper (no requiere instalar Maven)
├── AGENTS.md                Reglas de arquitectura para asistentes de IA
└── src/main/
    ├── java/cl/ipss/repaso/
    │   ├── RepasoApplication.java   Punto de entrada
    │   ├── config/        Seguridad y datos de prueba
    │   ├── controller/    Controladores (la C de MVC)
    │   ├── dto/           Datos que viajan entre controlador y vista
    │   ├── exception/     Errores de negocio y manejo global de errores
    │   ├── model/         Entidades JPA (la M de MVC)
    │   ├── repository/    Acceso a datos con Spring Data JPA
    │   └── service/       Reglas de negocio: interfaces e impl/
    └── resources/
        ├── application.properties
        └── templates/     Vistas Thymeleaf (la V de MVC)
```

## Problemas frecuentes

| Mensaje | Solución |
|---|---|
| `Communications link failure` | MySQL no está encendido o no usa el puerto 3306. |
| `Access denied for user` | Revisa `DB_USERNAME` y `DB_PASSWORD`. |
| `Could not resolve placeholder 'DEMO_PASSWORD'` | Falta definir la variable `DEMO_PASSWORD`. |
| Error de tablas después de cambiar una entidad | Borra la base con `DROP DATABASE repaso_espaciado;` y vuelve a iniciar: se recrea con los datos de prueba. |
| `./mvnw: Permission denied` (macOS o Linux) | Ejecuta `chmod +x mvnw`. |
