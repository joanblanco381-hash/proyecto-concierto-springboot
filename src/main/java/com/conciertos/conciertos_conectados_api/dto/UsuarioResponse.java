package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.RolUsuario;
import java.time.LocalDateTime;

public record UsuarioResponse(
        Long idUsuario,
        String documento,
        String nombreCompleto,
        String email,
        String telefono,
        String direccion,
        RolUsuario rol,
        LocalDateTime fechaRegistro,
        Boolean activo
) {
}
