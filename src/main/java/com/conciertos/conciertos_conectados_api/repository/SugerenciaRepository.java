package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.EstadoSugerencia;
import com.conciertos.conciertos_conectados_api.entity.Sugerencia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SugerenciaRepository extends JpaRepository<Sugerencia, Long> {

    List<Sugerencia> findAllByOrderByFechaCreacionDesc();

    List<Sugerencia> findByEstadoOrderByFechaCreacionDesc(EstadoSugerencia estado);
}
