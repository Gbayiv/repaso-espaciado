package cl.ipss.repaso.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Recurso principal del módulo de innovación: un mazo de tarjetas creado por un docente.
 */
@Entity
@Table(name = "mazos")
public class Mazo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String titulo;

    @Column(nullable = false, length = 60)
    private String ramo;

    @Column(length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoMazo estado;

    /** Docente dueño del mazo. LAZY: solo se carga cuando se necesita (evita consultas de más). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id")
    private Usuario autor;

    /** Al eliminar el mazo se eliminan también sus tarjetas. */
    @OneToMany(mappedBy = "mazo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Tarjeta> tarjetas = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime creadoEn;

    @Column(nullable = false)
    private LocalDateTime actualizadoEn;

    /** Constructor vacío que exige JPA. */
    protected Mazo() {
    }

    public Mazo(String titulo, String ramo, String descripcion, EstadoMazo estado, Usuario autor) {
        this.titulo = titulo;
        this.ramo = ramo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.autor = autor;
    }

    /** Agrega una tarjeta nueva a este mazo (se guarda junto con el mazo). */
    public void agregarTarjeta(String pregunta, String respuesta) {
        tarjetas.add(new Tarjeta(this, pregunta, respuesta));
    }

    /** JPA llama a este método justo antes de insertar el mazo. */
    @PrePersist
    void alCrear() {
        creadoEn = LocalDateTime.now();
        actualizadoEn = creadoEn;
    }

    /** JPA llama a este método justo antes de actualizar el mazo. */
    @PreUpdate
    void alActualizar() {
        actualizadoEn = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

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

    public Usuario getAutor() {
        return autor;
    }

    public List<Tarjeta> getTarjetas() {
        return tarjetas;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }
}
