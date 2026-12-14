package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import java.time.LocalDateTime;
import java.util.List;

public record EventoResponse(
        Long idEvento,
        RecintoResponse recinto,
        String titulo,
        String descripcion,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        Boolean esDestacado,
        EstadoEvento estado,
        LocalDateTime creadoEn,
        List<EventoArtistaResponse> artistas,
        List<LocalidadResponse> localidades
) {
}
