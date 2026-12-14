package com.conciertos.conciertos_conectados_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DetalleOrdenRequest(
        @NotNull Long idLocalidad,
        @NotNull @Positive Integer cantidad
) {
}
