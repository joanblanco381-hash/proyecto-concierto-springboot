package com.conciertos.conciertos_conectados_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OrdenRequest(
        @NotBlank @Size(max = 30) String documento,
        @NotBlank @Size(max = 150) String nombreCompleto,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 30) String telefono,
        @NotBlank @Size(max = 255) String direccion,
        @NotEmpty @Valid List<DetalleOrdenRequest> items
) {
}
