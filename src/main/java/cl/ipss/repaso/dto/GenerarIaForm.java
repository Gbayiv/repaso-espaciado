package cl.ipss.repaso.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario "Generar tarjetas con IA": el texto de apoyo y cuántas tarjetas crear.
 */
public class GenerarIaForm {

    @NotBlank(message = "Pega el texto de tus apuntes.")
    @Size(min = 50, max = 4000, message = "El texto debe tener entre 50 y 4000 caracteres.")
    private String texto;

    @Min(value = 1, message = "Pide al menos 1 tarjeta.")
    @Max(value = 10, message = "Pide como máximo 10 tarjetas.")
    private int cantidad = 5;

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
