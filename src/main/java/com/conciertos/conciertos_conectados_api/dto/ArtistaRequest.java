package com.conciertos.conciertos_conectados_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArtistaRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 80) String genero,
        @Size(max = 150) String giraActual
) {
}
