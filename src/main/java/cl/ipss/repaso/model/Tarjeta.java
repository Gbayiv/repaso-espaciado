package cl.ipss.repaso.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Tarjeta de estudio: una pregunta y su respuesta. Pertenece a un mazo.
 */
@Entity
@Table(name = "tarjetas")
public class Tarjeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String pregunta;

    @Column(nullable = false, length = 500)
    private String respuesta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mazo_id")
    private Mazo mazo;

    /** Constructor vacío que exige JPA. */
    protected Tarjeta() {
    }

    public Tarjeta(Mazo mazo, String pregunta, String respuesta) {
        this.mazo = mazo;
        this.pregunta = pregunta;
        this.respuesta = respuesta;
    }

    public Long getId() {
        return id;
    }

    public String getPregunta() {
        return pregunta;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public Mazo getMazo() {
        return mazo;
    }
}
