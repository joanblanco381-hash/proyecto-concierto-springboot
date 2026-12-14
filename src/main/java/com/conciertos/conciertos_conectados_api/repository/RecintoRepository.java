package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.Recinto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecintoRepository extends JpaRepository<Recinto, Long> {

    List<Recinto> findByCiudadIgnoreCase(String ciudad);
}
