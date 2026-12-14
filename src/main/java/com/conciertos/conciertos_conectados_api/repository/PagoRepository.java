package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.EstadoPago;
import com.conciertos.conciertos_conectados_api.entity.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByOrdenCodigoOrdenOrderByFechaPagoDesc(String codigoOrden);

    List<Pago> findByOrdenIdOrdenOrderByFechaPagoDesc(Long idOrden);

    boolean existsByOrdenIdOrdenAndEstado(Long idOrden, EstadoPago estado);
}
