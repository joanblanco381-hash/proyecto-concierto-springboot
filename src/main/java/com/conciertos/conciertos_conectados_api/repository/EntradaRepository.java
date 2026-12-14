package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.Entrada;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntradaRepository extends JpaRepository<Entrada, Long> {

    Optional<Entrada> findByCodigoQr(String codigoQr);

    List<Entrada> findByDetalleOrdenOrdenCodigoOrden(String codigoOrden);

    List<Entrada> findByDetalleOrdenOrdenIdOrden(Long idOrden);
}
