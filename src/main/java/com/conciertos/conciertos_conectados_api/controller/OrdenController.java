package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.OrdenRequest;
import com.conciertos.conciertos_conectados_api.dto.OrdenResponse;
import com.conciertos.conciertos_conectados_api.service.OrdenService;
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
@RequestMapping("/api/ordenes")
@Tag(name = "Órdenes", description = "Creación, consulta y cancelación de órdenes de compra")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping
    @Operation(summary = "Crear una nueva orden de compra")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Orden creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Localidad no encontrada"),
            @ApiResponse(responseCode = "409", description = "Cupo insuficiente o evento no disponible")
    })
    public ResponseEntity<OrdenResponse> crearOrden(
            @Valid @RequestBody OrdenRequest request,
            Authentication authentication
    ) {
        OrdenResponse creada = ordenService.crearOrden(request, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping
    @Operation(summary = "Listar todas las órdenes (ADMIN)")
    @ApiResponse(responseCode = "200", description = "Lista de órdenes")
    public ResponseEntity<List<OrdenResponse>> listarTodas() {
        return ResponseEntity.ok(ordenService.listarTodas());
    }

    @GetMapping("/mis-ordenes")
    @Operation(summary = "Listar las órdenes del usuario autenticado")
    @ApiResponse(responseCode = "200", description = "Lista de órdenes del usuario")
    public ResponseEntity<List<OrdenResponse>> listarMisOrdenes(Authentication authentication) {
        return ResponseEntity.ok(ordenService.listarMisOrdenes(authentication));
    }

    @GetMapping("/{codigoOrden}")
    @Operation(summary = "Obtener una orden por código")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden encontrada"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    public ResponseEntity<OrdenResponse> obtenerPorCodigo(
            @PathVariable String codigoOrden,
            Authentication authentication
    ) {
        return ResponseEntity.ok(ordenService.obtenerPorCodigo(codigoOrden, authentication));
    }

    @PostMapping("/{codigoOrden}/cancelar")
    @Operation(summary = "Cancelar una orden pendiente y liberar cupos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden cancelada"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada"),
            @ApiResponse(responseCode = "409", description = "La orden no está en estado PENDIENTE")
    })
    public ResponseEntity<OrdenResponse> cancelarOrden(
            @PathVariable String codigoOrden,
            Authentication authentication
    ) {
        return ResponseEntity.ok(ordenService.cancelarOrden(codigoOrden, authentication));
    }
}
