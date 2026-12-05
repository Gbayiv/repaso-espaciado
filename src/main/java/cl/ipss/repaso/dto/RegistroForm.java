package cl.ipss.repaso.dto;

import cl.ipss.repaso.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario de registro. Las anotaciones validan los datos en el servidor.
 */
public class RegistroForm {

    @NotBlank(message = "Escribe tu nombre.")
    @Size(max = 80, message = "El nombre puede tener hasta 80 caracteres.")
    private String nombre;

    @NotBlank(message = "Escribe tu correo.")
    @Email(message = "Escribe un correo válido.")
    @Size(max = 120, message = "El correo puede tener hasta 120 caracteres.")
    private String email;

    @NotBlank(message = "Escribe una contraseña.")
    @Size(min = 6, max = 60, message = "La contraseña debe tener entre 6 y 60 caracteres.")
    private String password;

    @NotNull(message = "Elige tu rol.")
    private Rol rol;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
