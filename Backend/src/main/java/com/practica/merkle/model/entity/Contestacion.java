package com.practica.merkle.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "CONTESTACION")
public class Contestacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "CLOB")
    private String contenido;

    private LocalDateTime fechaLlegada;

    @JsonIgnore // no muestra la pregunta entera en el json, solo su id "preguntaId"
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PREGUNTA_ID", nullable = false, unique = true)
    private Pregunta pregunta;

    public Contestacion() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaLlegada() {
        return fechaLlegada;
    }

    public void setFechaLlegada(LocalDateTime fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    public Pregunta getPregunta() {
        return pregunta;
    }

    public void setPregunta(Pregunta pregunta) {
        this.pregunta = pregunta;
    }

    // Getter calculado para obtener el ID de la pregunta
    @Transient
    public Long getPreguntaId() {
        return pregunta != null ? pregunta.getId() : null;
    }
}
