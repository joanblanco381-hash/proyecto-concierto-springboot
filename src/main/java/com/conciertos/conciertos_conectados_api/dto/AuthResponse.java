package com.conciertos.conciertos_conectados_api.dto;

public record AuthResponse(
        String token,
        String tipo,
        long expiracionMs,
        UsuarioResponse usuario
) {
}
