package com.conciertos.conciertos_conectados_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RecintoRequest(
        @NotBlank @Size(max = 150) String nombre,
        @NotBlank @Size(max = 100) String ciudad,
        @NotBlank @Size(max = 100) String departamento,
        @NotBlank @Size(max = 255) String direccion,
        @Positive Integer capacidadTotal
) {
}
