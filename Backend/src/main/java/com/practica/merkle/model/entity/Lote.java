
package com.practica.merkle.model.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "LOTE")
public class Lote {

    public enum Estado {
        PENDIENTE,
        PROCESANDO,
        FINALIZADO,
        FINALIZADO_CON_ERRORES
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    private LocalDateTime fechaSubida;

    @Enumerated(EnumType.STRING)
    private Estado estado;

    @JsonIgnore // evita que el json entre en bucle entre el lote y sus preguntas
    @OneToMany(mappedBy = "lote", cascade = CascadeType.ALL)
    private List<Pregunta> preguntas = new ArrayList<>();

    // Constructor vacío obligatorio para JPA
    public Lote() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDateTime getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(LocalDateTime fechaSubida) {
        this.fechaSubida = fechaSubida;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public List<Pregunta> getPreguntas() {
        return preguntas;
    }

    public void setPreguntas(List<Pregunta> preguntas) {
        this.preguntas = preguntas;
    }
}


