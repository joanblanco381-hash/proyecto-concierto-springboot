package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.EstadoSugerencia;
import java.time.LocalDateTime;

public record SugerenciaResponse(
        Long idSugerencia,
        Long idUsuario,
        String nombre,
        String email,
        String mensaje,
        LocalDateTime fechaCreacion,
        EstadoSugerencia estado
) {
}
