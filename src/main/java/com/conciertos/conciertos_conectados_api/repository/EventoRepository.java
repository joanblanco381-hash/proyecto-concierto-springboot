package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import com.conciertos.conciertos_conectados_api.entity.Evento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    List<Evento> findByEstadoOrderByFechaInicioAsc(EstadoEvento estado);

    List<Evento> findByEsDestacadoTrueOrderByFechaInicioAsc();

    List<Evento> findByRecintoCiudadIgnoreCaseOrderByFechaInicioAsc(String ciudad);

    List<Evento> findAllByOrderByFechaInicioAsc();

    boolean existsByRecintoIdRecinto(Long idRecinto);
}
