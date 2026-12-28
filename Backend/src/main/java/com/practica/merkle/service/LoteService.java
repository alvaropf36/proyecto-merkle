package com.practica.merkle.service;

import com.practica.merkle.exception.CsvInvalidoException;
import com.practica.merkle.exception.LoteNoEncontradoException;
import com.practica.merkle.model.entity.Contestacion;
import com.practica.merkle.model.entity.Lote;
import com.practica.merkle.model.entity.Pregunta;
import com.practica.merkle.repository.ContestacionRepository;
import com.practica.merkle.repository.LoteRepository;
import com.practica.merkle.repository.PreguntaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LoteService {

    private final LoteRepository loteRepository;
    private final PreguntaRepository preguntaRepository;
    private final ContestacionRepository contestacionRepository;

    public LoteService(LoteRepository loteRepository, PreguntaRepository preguntaRepository, ContestacionRepository contestacionRepository) {
        this.loteRepository = loteRepository;
        this.preguntaRepository = preguntaRepository;
        this.contestacionRepository = contestacionRepository;
    }

    @Transactional
    public Lote registrarDesdeFichero(String titulo, MultipartFile archivo) {

        // Comprueba los datos recibidos
        if (titulo == null || titulo.isBlank()) {
            throw new CsvInvalidoException("El titulo del lote es obligatorio");
        }
        if (archivo == null || archivo.isEmpty()) {
            throw new CsvInvalidoException("El archivo CSV está vacio");
        }

        //Crea y guarda el lote
        Lote lote = new Lote();
        lote.setTitulo(titulo.trim());
        lote.setFechaSubida(LocalDateTime.now());
        lote.setEstado(Lote.Estado.PENDIENTE);
        Lote loteGuardado = loteRepository.save(lote);

        int totalPreguntas = 0;

        // Lee el csv
        try (BufferedReader br = new BufferedReader(new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8))) {

            // Comprueba la cabecera del csv, sino no tira la excepcion
            String cabecera = br.readLine();
            if (cabecera != null && cabecera.startsWith("\uFEFF")) {
                cabecera = cabecera.substring(1);
            }
            if (cabecera == null || !cabecera.trim().equalsIgnoreCase("pregunta")) {
                throw new CsvInvalidoException("La cabecera del CSV debe ser: pregunta");
            }

            //Por cada linea escrita crea un pregunta, sino tira la excepcion de que no peude leerlo
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                Pregunta pregunta = new Pregunta();
                pregunta.setEnunciado(linea.trim());
                pregunta.setEstado(Pregunta.Estado.PENDIENTE);
                pregunta.setLote(loteGuardado);
                preguntaRepository.save(pregunta);
                totalPreguntas++;
            }

        } catch (IOException ex) {
            throw new CsvInvalidoException("No se pudo leer el archivo CSV");
        }

        // Comprueba que hay preguntas, sino tira la excepcion
        if (totalPreguntas == 0) {
            throw new CsvInvalidoException("El CSV no contiene ninguna pregunta");
        }

        return loteGuardado;
    }

    // Este metodo devuelve los lotes guardados
    public List<Lote> verLotes() {
        return loteRepository.findAll();
    }

    // Busca un lote por su id y si no existe tira la excepcion
    public Lote verLote(Long id) {
        return loteRepository.findById(id).orElseThrow(() -> new LoteNoEncontradoException(id));
    }

    //devuelve las preguntas del lote en orden
    public List<Pregunta> verPreguntas(Long loteId) {
        verLote(loteId);
        return preguntaRepository.findByLoteIdOrderByIdAsc(loteId);
    }

    // devuelve las respuestas del lote
    public List<Contestacion> verContestaciones(Long loteId) {
        verLote(loteId);
        return contestacionRepository.findByPreguntaLoteId(loteId);
    }

    //cuenta el estado de las preguntas del lote
    public Map<String, Long> calcularAvance(Long loteId) {
        verLote(loteId);

        long pendientes = preguntaRepository.countByLoteIdAndEstado(loteId, Pregunta.Estado.PENDIENTE);
        long procesando = preguntaRepository.countByLoteIdAndEstado(loteId, Pregunta.Estado.PROCESANDO);
        long completadas = preguntaRepository.countByLoteIdAndEstado(loteId, Pregunta.Estado.COMPLETADO);
        long conError = preguntaRepository.countByLoteIdAndEstado(loteId, Pregunta.Estado.ERROR);

        Map<String, Long> avance = new HashMap<>();
        avance.put("total", pendientes + procesando + completadas + conError);
        avance.put("pendientes", pendientes);
        avance.put("procesando", procesando);
        avance.put("completadas", completadas);
        avance.put("conError", conError);
        return avance;
    }

    // guarda los cambios del lote
    public Lote actualizarLote(Lote lote) {
        return loteRepository.save(lote);
    }


}