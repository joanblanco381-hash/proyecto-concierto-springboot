package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EventoRequest(
        @NotNull Long idRecinto,
        @NotBlank @Size(max = 200) String titulo,
        String descripcion,
        @NotNull LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        Boolean esDestacado,
        EstadoEvento estado
) {
}
