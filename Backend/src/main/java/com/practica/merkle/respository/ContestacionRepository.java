package com.practica.merkle.respository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.practica.merkle.model.entity.Contestacion;

public interface ContestacionRepository extends JpaRepository<Contestacion, Long> {

    List<Contestacion> findByPreguntaLoteId(Long loteId);

}

