package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.EstadoEntrada;
import java.time.LocalDateTime;

public record EntradaResponse(
        Long idEntrada,
        Long idDetalle,
        String codigoOrden,
        String nombreLocalidad,
        String tituloEvento,
        String codigoQr,
        EstadoEntrada estado,
        LocalDateTime fechaUso
) {
}
