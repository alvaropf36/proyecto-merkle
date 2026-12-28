
package com.practica.merkle;

import com.practica.merkle.model.entity.Lote;
import com.practica.merkle.model.entity.Pregunta;
import com.practica.merkle.model.entity.Contestacion;

import com.practica.merkle.respository.LoteRepository;
import com.practica.merkle.respository.PreguntaRepository;
import com.practica.merkle.respository.ContestacionRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PersistenciaRepositoryTest {

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private PreguntaRepository preguntaRepository;

    @Autowired
    private ContestacionRepository contestacionRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void guardarYLeerDatos() {

        // 1. Crear un lote
        Lote lote = new Lote();
        lote.setTitulo("Lote de prueba");
        lote.setFechaSubida(LocalDateTime.now());
        lote.setEstado(Lote.Estado.PENDIENTE);

        // 2. Crear una pregunta
        Pregunta pregunta = new Pregunta();
        pregunta.setEnunciado("¿Qué es Java?");
        pregunta.setEstado(Pregunta.Estado.PENDIENTE);
        pregunta.setLote(lote);

        // Añadir la pregunta al lote
        lote.getPreguntas().add(pregunta);

        // 3. Guardar el lote y su pregunta
        Lote loteGuardado = loteRepository.save(lote);

        entityManager.flush();

        assertNotNull(loteGuardado.getId());
        assertNotNull(pregunta.getId());

        // 4. Crear una contestación
        Contestacion contestacion = new Contestacion();
        contestacion.setContenido("Java es un lenguaje de programación.");
        contestacion.setFechaLlegada(LocalDateTime.now());
        contestacion.setPregunta(pregunta);

        contestacionRepository.save(contestacion);

        entityManager.flush();

        assertNotNull(contestacion.getId());

        // 5. Limpiar la memoria de JPA
        // Así obligamos a recuperar los datos de la BD.
        entityManager.clear();

        // 6. Leer el lote desde Oracle
        Lote loteLeido = loteRepository.findById(loteGuardado.getId())
                .orElseThrow();

        assertEquals("Lote de prueba", loteLeido.getTitulo());
        assertEquals(Lote.Estado.PENDIENTE, loteLeido.getEstado());

        // 7. Leer la pregunta desde Oracle
        Pregunta preguntaLeida = preguntaRepository
                .findById(pregunta.getId())
                .orElseThrow();

        assertEquals("¿Qué es Java?", preguntaLeida.getEnunciado());

        // 8. Leer la contestación desde Oracle
        Contestacion contestacionLeida = contestacionRepository
                .findById(contestacion.getId())
                .orElseThrow();

        assertEquals(
                "Java es un lenguaje de programación.",
                contestacionLeida.getContenido()
        );

        // 9. Comprobar la consulta personalizada
        assertEquals(
                1,
                contestacionRepository.findByPreguntaLoteId(loteGuardado.getId()).size()
        );

        System.out.println("PRUEBA DE PERSISTENCIA CORRECTA");
    }
}

