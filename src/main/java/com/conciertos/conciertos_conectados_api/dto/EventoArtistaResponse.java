package com.conciertos.conciertos_conectados_api.dto;

public record EventoArtistaResponse(
        Long idArtista,
        String nombreArtista,
        String genero,
        String giraActual,
        Short ordenPresentacion,
        Boolean esPrincipal
) {
}
