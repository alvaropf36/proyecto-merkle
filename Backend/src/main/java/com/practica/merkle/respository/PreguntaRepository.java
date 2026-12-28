package com.practica.merkle.respository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.practica.merkle.model.entity.Pregunta;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {


    List<Pregunta> findByLoteIdOrderByIdAsc(Long loteId);

      Optional<Pregunta> findFirstByLoteIdAndEstadoOrderByIdAsc(
            Long loteId, Pregunta.Estado estado);

    long countByLoteIdAndEstado(Long loteId, Pregunta.Estado estado);

}

