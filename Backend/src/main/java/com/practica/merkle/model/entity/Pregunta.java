
package com.practica.merkle.model.entity;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "PREGUNTA")
public class Pregunta {

    public enum Estado {
        PENDIENTE,
        PROCESANDO,
        COMPLETADO,
        ERROR
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "CLOB")
    private String enunciado;

    @Enumerated(EnumType.STRING)
    private Estado estado;

    @Column(columnDefinition = "CLOB")
    private String detalleError;

    @JsonIgnore // para evitar que el json entre en bucle entre el lote y sus preguntas
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LOTE_ID", nullable = false)
    private Lote lote;


    public Pregunta() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getDetalleError() {
        return detalleError;
    }

    public void setDetalleError(String detalleError) {
        this.detalleError = detalleError;
    }

    public Lote getLote() {
        return lote;
    }

    public void setLote(Lote lote) {
        this.lote = lote;
    }
}
