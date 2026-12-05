package cl.ipss.repaso.service;

import cl.ipss.repaso.dto.TarjetaForm;

import java.util.List;

/**
 * Asistente de inteligencia artificial que propone tarjetas de estudio a partir de un texto.
 */
public interface AsistenteIaService {

    /**
     * Pide a la IA tarjetas de pregunta y respuesta.
     *
     * @param texto    apuntes o guía que pega el docente
     * @param cantidad número de tarjetas que se quieren
     * @return tarjetas propuestas (el docente puede borrar las que no le sirvan)
     */
    List<TarjetaForm> generarTarjetas(String texto, int cantidad);
}
