package cl.ipss.repaso.service;

import cl.ipss.repaso.dto.RegistroForm;

/**
 * Operaciones sobre usuarios.
 */
public interface UsuarioService {

    /**
     * Registra un usuario nuevo con su contraseña cifrada.
     *
     * @param form datos del formulario de registro
     */
    void registrar(RegistroForm form);
}
