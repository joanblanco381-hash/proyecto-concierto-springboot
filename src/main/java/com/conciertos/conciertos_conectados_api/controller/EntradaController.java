package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.EntradaResponse;
import com.conciertos.conciertos_conectados_api.service.EntradaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/entradas")
@Tag(name = "Entradas", description = "Consulta y control de acceso de entradas QR")
public class EntradaController {

    private final EntradaService entradaService;

    public EntradaController(EntradaService entradaService) {
        this.entradaService = entradaService;
    }

    @GetMapping("/orden/{codigoOrden}")
    @Operation(summary = "Listar entradas generadas para una orden")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de entradas"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    public ResponseEntity<List<EntradaResponse>> listarPorOrden(
            @PathVariable String codigoOrden,
            Authentication authentication
    ) {
        return ResponseEntity.ok(entradaService.listarPorOrden(codigoOrden, authentication));
    }

    @GetMapping("/{codigoQr}")
    @Operation(summary = "Consultar entrada por código QR")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada encontrada"),
            @ApiResponse(responseCode = "404", description = "Entrada no encontrada")
    })
    public ResponseEntity<EntradaResponse> obtenerPorCodigoQr(
            @PathVariable String codigoQr,
            Authentication authentication
    ) {
        return ResponseEntity.ok(entradaService.obtenerPorCodigoQr(codigoQr, authentication));
    }

    @PatchMapping("/{codigoQr}/usar")
    @Operation(summary = "Registrar uso de una entrada válida en puerta (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada marcada como USADA"),
            @ApiResponse(responseCode = "404", description = "Entrada no encontrada"),
            @ApiResponse(responseCode = "409", description = "La entrada ya fue usada o anulada")
    })
    public ResponseEntity<EntradaResponse> usarEntrada(@PathVariable String codigoQr) {
        return ResponseEntity.ok(entradaService.usarEntrada(codigoQr));
    }

    @PatchMapping("/{codigoQr}/anular")
    @Operation(summary = "Anular una entrada válida (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada marcada como ANULADA"),
            @ApiResponse(responseCode = "404", description = "Entrada no encontrada"),
            @ApiResponse(responseCode = "409", description = "La entrada ya fue usada o anulada")
    })
    public ResponseEntity<EntradaResponse> anularEntrada(@PathVariable String codigoQr) {
        return ResponseEntity.ok(entradaService.anularEntrada(codigoQr));
    }
}
