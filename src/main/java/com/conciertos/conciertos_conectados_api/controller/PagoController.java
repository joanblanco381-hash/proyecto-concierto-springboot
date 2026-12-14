package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.PagoRequest;
import com.conciertos.conciertos_conectados_api.dto.PagoResponse;
import com.conciertos.conciertos_conectados_api.service.PagoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagos")
@Tag(name = "Pagos", description = "Registro de pagos y emisión automática de entradas QR")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PostMapping
    @Operation(summary = "Registrar el pago de una orden pendiente y generar entradas")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pago aprobado y entradas generadas"),
            @ApiResponse(responseCode = "400", description = "Monto o datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada"),
            @ApiResponse(responseCode = "409", description = "La orden ya fue pagada o cancelada")
    })
    public ResponseEntity<PagoResponse> registrarPago(
            @Valid @RequestBody PagoRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoService.registrarPago(request, authentication));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pago por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pago encontrado"),
            @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    public ResponseEntity<PagoResponse> obtenerPorId(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(pagoService.obtenerPorId(id, authentication));
    }

    @GetMapping("/orden/{codigoOrden}")
    @Operation(summary = "Listar pagos asociados a una orden")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de pagos"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    public ResponseEntity<List<PagoResponse>> listarPorOrden(
            @PathVariable String codigoOrden,
            Authentication authentication
    ) {
        return ResponseEntity.ok(pagoService.listarPorOrden(codigoOrden, authentication));
    }
}
