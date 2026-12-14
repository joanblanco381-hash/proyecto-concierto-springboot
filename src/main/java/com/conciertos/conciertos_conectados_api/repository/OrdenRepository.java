package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.Orden;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    Optional<Orden> findByCodigoOrden(String codigoOrden);

    List<Orden> findByUsuarioIdUsuarioOrderByFechaOrdenDesc(Long idUsuario);

    List<Orden> findAllByOrderByFechaOrdenDesc();
}
