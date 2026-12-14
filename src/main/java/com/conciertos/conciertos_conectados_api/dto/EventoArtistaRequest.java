package com.conciertos.conciertos_conectados_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EventoArtistaRequest(
        @NotNull Long idArtista,
        @NotNull @Positive Short ordenPresentacion,
        @NotNull Boolean esPrincipal
) {
}
