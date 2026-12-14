package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.EstadoOrden;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdenResponse(
        Long idOrden,
        String codigoOrden,
        Long idUsuario,
        String documentoUsuario,
        String nombreUsuario,
        LocalDateTime fechaOrden,
        BigDecimal subtotal,
        BigDecimal impuestos,
        BigDecimal total,
        EstadoOrden estado,
        List<DetalleOrdenResponse> detalles
) {
}
