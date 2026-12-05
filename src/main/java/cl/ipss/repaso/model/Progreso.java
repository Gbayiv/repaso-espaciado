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
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

/**
 * Progreso de UN estudiante con UNA tarjeta: guarda los datos del algoritmo SM-2
 * y la fecha del próximo repaso. Cada estudiante tiene su propio calendario.
 */
@Entity
@Table(name = "progresos",
        uniqueConstraints = @UniqueConstraint(columnNames = {"estudiante_id", "tarjeta_id"}))
public class Progreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id")
    private Usuario estudiante;

    /** Si se borra la tarjeta, la base de datos borra también su progreso. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tarjeta_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Tarjeta tarjeta;

    /** Cuántas veces seguidas la recordó bien. */
    @Column(nullable = false)
    private int repeticiones;

    /** Días que faltan entre este repaso y el siguiente. */
    @Column(nullable = false)
    private int intervaloDias;

    /** Qué tan fácil le resulta la tarjeta (SM-2 parte en 2,5 y nunca baja de 1,3). */
    @Column(nullable = false)
    private double factorFacilidad = 2.5;

    @Column(nullable = false)
    private LocalDate proximoRepaso;

    private LocalDate ultimoRepaso;

    /** Constructor vacío que exige JPA. */
    protected Progreso() {
    }

    public Progreso(Usuario estudiante, Tarjeta tarjeta) {
        this.estudiante = estudiante;
        this.tarjeta = tarjeta;
        this.proximoRepaso = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public Usuario getEstudiante() {
        return estudiante;
    }

    public Tarjeta getTarjeta() {
        return tarjeta;
    }

    public int getRepeticiones() {
        return repeticiones;
    }

    public void setRepeticiones(int repeticiones) {
        this.repeticiones = repeticiones;
    }

    public int getIntervaloDias() {
        return intervaloDias;
    }

    public void setIntervaloDias(int intervaloDias) {
        this.intervaloDias = intervaloDias;
    }

    public double getFactorFacilidad() {
        return factorFacilidad;
    }

    public void setFactorFacilidad(double factorFacilidad) {
        this.factorFacilidad = factorFacilidad;
    }

    public LocalDate getProximoRepaso() {
        return proximoRepaso;
    }

    public void setProximoRepaso(LocalDate proximoRepaso) {
        this.proximoRepaso = proximoRepaso;
    }

    public LocalDate getUltimoRepaso() {
        return ultimoRepaso;
    }

    public void setUltimoRepaso(LocalDate ultimoRepaso) {
        this.ultimoRepaso = ultimoRepaso;
    }
}
