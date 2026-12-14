package com.conciertos.conciertos_conectados_api.dto;

public record RecintoResponse(
        Long idRecinto,
        String nombre,
        String ciudad,
        String departamento,
        String direccion,
        Integer capacidadTotal
) {
}
