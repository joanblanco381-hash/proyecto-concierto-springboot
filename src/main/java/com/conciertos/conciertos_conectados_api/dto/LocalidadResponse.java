package com.conciertos.conciertos_conectados_api.dto;

import java.math.BigDecimal;

public record LocalidadResponse(
        Long idLocalidad,
        Long idEvento,
        String nombre,
        BigDecimal precio,
        Integer capacidadTotal,
        Integer entradasDisponibles
) {
}
