package com.conciertos.conciertos_conectados_api.dto;

import com.conciertos.conciertos_conectados_api.entity.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank @Size(max = 30) String documento,
        @NotBlank @Size(max = 150) String nombreCompleto,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 30) String telefono,
        @NotBlank @Size(max = 255) String direccion,
        @NotNull RolUsuario rol,
        @Size(min = 6, max = 100) String password,
        Boolean activo
) {
}
