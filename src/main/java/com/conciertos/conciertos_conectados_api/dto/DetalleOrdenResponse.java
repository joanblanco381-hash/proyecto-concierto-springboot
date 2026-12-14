package com.conciertos.conciertos_conectados_api.dto;

import java.math.BigDecimal;

public record DetalleOrdenResponse(
        Long idDetalle,
        Long idLocalidad,
        String localidad,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotalLinea
) {
}
