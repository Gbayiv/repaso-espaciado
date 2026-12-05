package cl.ipss.repaso.service.impl;

import cl.ipss.repaso.dto.TarjetaForm;
import cl.ipss.repaso.exception.ReglaNegocioException;
import cl.ipss.repaso.service.AsistenteIaService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Asistente de IA con Gemini de Google (API REST generateContent).
 * La clave se lee de la variable de entorno GEMINI_API_KEY: nunca está escrita en el código.
 * Si la IA falla, se lanza una ReglaNegocioException con un mensaje claro y la aplicación sigue funcionando.
 */
@Service
public class GeminiAsistenteIaService implements AsistenteIaService {

    private static final Logger log = LoggerFactory.getLogger(GeminiAsistenteIaService.class);

    /** Modelos de respaldo, por si el modelo configurado no está disponible en la cuenta. */
    private static final List<String> MODELOS_RESPALDO = List.of("gemini-flash-lite-latest", "gemini-3.5-flash");

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String modelo;

    public GeminiAsistenteIaService(ObjectMapper objectMapper,
                                    @Value("${ia.gemini.url}") String url,
                                    @Value("${ia.gemini.api-key}") String apiKey,
                                    @Value("${ia.gemini.modelo}") String modelo) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(10_000);
        fabrica.setReadTimeout(60_000);
        this.restClient = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.modelo = modelo;
    }

    @Override
    public List<TarjetaForm> generarTarjetas(String texto, int cantidad) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ReglaNegocioException(
                    "La IA no está configurada: falta la variable de entorno GEMINI_API_KEY.");
        }
        String respuesta = consultar(crearPrompt(texto, cantidad));
        return convertirEnTarjetas(respuesta, cantidad);
    }

    /** Instrucciones para la IA: pedimos solo un arreglo JSON para poder leerlo con seguridad. */
    private String crearPrompt(String texto, int cantidad) {
        return """
                Eres un asistente para docentes. A partir del texto de abajo, crea %d tarjetas de estudio \
                en español para repaso espaciado. Cada tarjeta tiene una pregunta breve y su respuesta \
                correcta en una o dos oraciones. Responde SOLO con un arreglo JSON, sin texto adicional, \
                con este formato: [{"pregunta": "...", "respuesta": "..."}]

                Texto:
                %s
                """.formatted(cantidad, texto);
    }

    /** Envía el prompt a Gemini. Si un modelo no existe (error 404), prueba con el siguiente. */
    private String consultar(String prompt) {
        Map<String, Object> cuerpo = Map.of("contents",
                List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
        List<String> modelos = new ArrayList<>();
        modelos.add(modelo);
        modelos.addAll(MODELOS_RESPALDO);
        for (String nombreModelo : modelos) {
            try {
                JsonNode respuesta = restClient.post()
                        .uri("/models/{modelo}:generateContent", nombreModelo)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(cuerpo)
                        .retrieve()
                        .body(JsonNode.class);
                return extraerTexto(respuesta);
            } catch (HttpClientErrorException.NotFound e) {
                log.warn("El modelo {} no está disponible; se prueba el siguiente.", nombreModelo);
            } catch (HttpClientErrorException.TooManyRequests e) {
                throw new ReglaNegocioException(
                        "La IA recibió demasiadas solicitudes. Espera un minuto e inténtalo de nuevo.");
            } catch (HttpClientErrorException e) {
                log.warn("Gemini rechazó la solicitud: {}", e.getResponseBodyAsString());
                throw new ReglaNegocioException("La IA rechazó la solicitud (código "
                        + e.getStatusCode().value() + "). Revisa tu GEMINI_API_KEY.");
            } catch (RestClientException e) {
                log.warn("No se pudo conectar con Gemini", e);
                throw new ReglaNegocioException(
                        "No se pudo conectar con la IA. Revisa tu conexión a internet e inténtalo de nuevo.");
            }
        }
        throw new ReglaNegocioException(
                "Ningún modelo de IA está disponible. Define la variable de entorno GEMINI_MODEL.");
    }

    /** Junta el texto de la respuesta de Gemini (ignora las partes de "pensamiento" del modelo). */
    private String extraerTexto(JsonNode respuesta) {
        StringBuilder texto = new StringBuilder();
        if (respuesta != null) {
            for (JsonNode parte : respuesta.path("candidates").path(0).path("content").path("parts")) {
                if (!parte.path("thought").asBoolean(false)) {
                    texto.append(parte.path("text").asText(""));
                }
            }
        }
        return texto.toString();
    }

    /** Lee el arreglo JSON de la respuesta y lo convierte en tarjetas válidas. */
    private List<TarjetaForm> convertirEnTarjetas(String respuesta, int cantidad) {
        int inicio = respuesta.indexOf('[');
        int fin = respuesta.lastIndexOf(']');
        if (inicio < 0 || fin <= inicio) {
            throw new ReglaNegocioException("La IA respondió en un formato inesperado. Inténtalo de nuevo.");
        }
        try {
            JsonNode arreglo = objectMapper.readTree(respuesta.substring(inicio, fin + 1));
            List<TarjetaForm> tarjetas = new ArrayList<>();
            for (JsonNode nodo : arreglo) {
                String pregunta = recortar(nodo.path("pregunta").asText(""), 300);
                String respuestaTarjeta = recortar(nodo.path("respuesta").asText(""), 500);
                if (!pregunta.isBlank() && !respuestaTarjeta.isBlank() && tarjetas.size() < cantidad) {
                    tarjetas.add(new TarjetaForm(pregunta, respuestaTarjeta));
                }
            }
            if (tarjetas.isEmpty()) {
                throw new ReglaNegocioException("La IA no propuso tarjetas válidas. Prueba con un texto más largo.");
            }
            return tarjetas;
        } catch (JsonProcessingException e) {
            throw new ReglaNegocioException("La IA respondió en un formato inesperado. Inténtalo de nuevo.");
        }
    }

    /** Quita espacios sobrantes y corta el texto si supera el máximo permitido en la base de datos. */
    private static String recortar(String texto, int maximo) {
        String limpio = texto.trim();
        return limpio.length() > maximo ? limpio.substring(0, maximo) : limpio;
    }
}
