package com.conciertos.conciertos_conectados_api.repository;

import com.conciertos.conciertos_conectados_api.entity.DetalleOrden;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {
}
