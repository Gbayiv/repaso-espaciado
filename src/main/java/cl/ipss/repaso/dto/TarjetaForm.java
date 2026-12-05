package cl.ipss.repaso.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario para agregar una tarjeta (también lo usa la IA para proponer tarjetas).
 */
public class TarjetaForm {

    @NotBlank(message = "Escribe la pregunta.")
    @Size(max = 300, message = "La pregunta puede tener hasta 300 caracteres.")
    private String pregunta;

    @NotBlank(message = "Escribe la respuesta.")
    @Size(max = 500, message = "La respuesta puede tener hasta 500 caracteres.")
    private String respuesta;

    /** Constructor vacío: Spring lo usa para rellenar el formulario. */
    public TarjetaForm() {
    }

    public TarjetaForm(String pregunta, String respuesta) {
        this.pregunta = pregunta;
        this.respuesta = respuesta;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }
}
