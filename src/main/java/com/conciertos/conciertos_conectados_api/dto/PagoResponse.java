package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.EstadoPago;
import com.conciertos.conciertos_conectados_api.entity.MetodoPago;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(
        Long idPago,
        Long idOrden,
        String codigoOrden,
        MetodoPago metodoPago,
        String referenciaExterna,
        BigDecimal monto,
        EstadoPago estado,
        LocalDateTime fechaPago
) {
}
