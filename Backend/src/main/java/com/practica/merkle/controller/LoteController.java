package com.practica.merkle.controller;

import com.practica.merkle.model.entity.Contestacion;
import com.practica.merkle.model.entity.Lote;
import com.practica.merkle.model.entity.Pregunta;
import com.practica.merkle.service.LoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/lotes")
public class LoteController {

    private final LoteService loteService;

    public LoteController(LoteService loteService) {
        this.loteService = loteService;
    }

    // recibe el titulo y el csv y crea el lote con sus preguntas
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) // consumes = MediaType.MULTIPART_FORM_DATA_VALUE significa q solo acepta las peticiones q lleguen con el formato multipart/from-data
    public ResponseEntity<Lote> subirLote(@RequestParam("titulo") String titulo, @RequestParam("archivo") MultipartFile archivo) {
        Lote lote = loteService.registrarDesdeFichero(titulo, archivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(lote);
    }

    // devuelve lista con todos los lotes
    @GetMapping
    public ResponseEntity<List<Lote>> consultarLotes() {
        return ResponseEntity.ok(loteService.verLotes());
    }

    // devuelve un lote por su id
    @GetMapping("/{id}")
    public ResponseEntity<Lote> consultarLote(@PathVariable Long id) {
        return ResponseEntity.ok(loteService.verLote(id));
    }

    // devuelve las preguntas de un lote indicado por su id
    @GetMapping("/{id}/preguntas")
    public ResponseEntity<List<Pregunta>> consultarPreguntas(@PathVariable Long id) {
        return ResponseEntity.ok(loteService.verPreguntas(id));
    }

    // devuelve las contestaciones de un lote
    @GetMapping("/{id}/contestaciones")
    public ResponseEntity<List<Contestacion>> consultarContestaciones(@PathVariable Long id) {
        return ResponseEntity.ok(loteService.verContestaciones(id));
    }

    // nos devuelve cuantas preguntas hay en cada estado
    @GetMapping("/{id}/avance")
    public ResponseEntity<Map<String, Long>> consultarEstado(@PathVariable Long id) {
        return ResponseEntity.ok(loteService.calcularEstado(id));
    }
}
