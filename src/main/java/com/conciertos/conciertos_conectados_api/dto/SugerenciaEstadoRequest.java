package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.EstadoSugerencia;
import jakarta.validation.constraints.NotNull;

public record SugerenciaEstadoRequest(
        @NotNull EstadoSugerencia estado
) {
}
