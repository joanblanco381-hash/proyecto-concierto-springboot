package com.conciertos.conciertos_conectados_api.dto;

public record ArtistaResponse(
        Long idArtista,
        String nombre,
        String genero,
        String giraActual
) {
}
