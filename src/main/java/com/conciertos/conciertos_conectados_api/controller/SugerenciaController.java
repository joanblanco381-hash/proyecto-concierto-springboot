package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.SugerenciaEstadoRequest;
import com.conciertos.conciertos_conectados_api.dto.SugerenciaRequest;
import com.conciertos.conciertos_conectados_api.dto.SugerenciaResponse;
import com.conciertos.conciertos_conectados_api.entity.EstadoSugerencia;
import com.conciertos.conciertos_conectados_api.service.SugerenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sugerencias")
@Tag(name = "Sugerencias", description = "Buzón público de sugerencias y gestión administrativa")
public class SugerenciaController {

    private final SugerenciaService sugerenciaService;

    public SugerenciaController(SugerenciaService sugerenciaService) {
        this.sugerenciaService = sugerenciaService;
    }

    @PostMapping
    @Operation(summary = "Enviar una nueva sugerencia")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Sugerencia registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public ResponseEntity<SugerenciaResponse> crear(
            @Valid @RequestBody SugerenciaRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sugerenciaService.crear(request, authentication));
    }

    @GetMapping
    @Operation(summary = "Listar sugerencias con filtro opcional por estado (ADMIN)")
    @ApiResponse(responseCode = "200", description = "Lista de sugerencias")
    public ResponseEntity<List<SugerenciaResponse>> listar(
            @RequestParam(required = false) EstadoSugerencia estado
    ) {
        return ResponseEntity.ok(sugerenciaService.listar(estado));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener sugerencia por ID (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sugerencia encontrada"),
            @ApiResponse(responseCode = "404", description = "Sugerencia no encontrada")
    })
    public ResponseEntity<SugerenciaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(sugerenciaService.obtenerPorId(id));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de una sugerencia (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "Estado inválido"),
            @ApiResponse(responseCode = "404", description = "Sugerencia no encontrada")
    })
    public ResponseEntity<SugerenciaResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody SugerenciaEstadoRequest request
    ) {
        return ResponseEntity.ok(sugerenciaService.actualizarEstado(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar sugerencia por ID (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Sugerencia eliminada"),
            @ApiResponse(responseCode = "404", description = "Sugerencia no encontrada")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        sugerenciaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
