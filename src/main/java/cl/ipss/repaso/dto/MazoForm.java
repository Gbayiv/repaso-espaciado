package cl.ipss.repaso.dto;

import cl.ipss.repaso.model.EstadoMazo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario para crear o editar un mazo.
 */
public class MazoForm {

    @NotBlank(message = "Escribe un título.")
    @Size(max = 80, message = "El título puede tener hasta 80 caracteres.")
    private String titulo;

    @NotBlank(message = "Escribe el ramo.")
    @Size(max = 60, message = "El ramo puede tener hasta 60 caracteres.")
    private String ramo;

    @Size(max = 500, message = "La descripción puede tener hasta 500 caracteres.")
    private String descripcion;

    @NotNull(message = "Elige un estado.")
    private EstadoMazo estado = EstadoMazo.BORRADOR;

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getRamo() {
        return ramo;
    }

    public void setRamo(String ramo) {
        this.ramo = ramo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public EstadoMazo getEstado() {
        return estado;
    }

    public void setEstado(EstadoMazo estado) {
        this.estado = estado;
    }
}
