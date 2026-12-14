package com.conciertos.conciertos_conectados_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record LocalidadRequest(
        @NotNull Long idEvento,
        @NotBlank @Size(max = 120) String nombre,
        @NotNull @DecimalMin("0.00") BigDecimal precio,
        @NotNull @Positive Integer capacidadTotal,
        @PositiveOrZero Integer entradasDisponibles
) {
}
