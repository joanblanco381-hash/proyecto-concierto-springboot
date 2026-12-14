package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.LocalidadRequest;
import com.conciertos.conciertos_conectados_api.dto.LocalidadResponse;
import com.conciertos.conciertos_conectados_api.service.LocalidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/localidades")
@Tag(name = "Localidades", description = "Consulta y administración de localidades por evento")
public class LocalidadController {

    private final LocalidadService localidadService;

    public LocalidadController(LocalidadService localidadService) {
        this.localidadService = localidadService;
    }

    @GetMapping
    @Operation(summary = "Listar localidades de un evento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de localidades"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    public ResponseEntity<List<LocalidadResponse>> listarPorEvento(@RequestParam Long idEvento) {
        return ResponseEntity.ok(localidadService.listarPorEvento(idEvento));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener localidad por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Localidad encontrada"),
            @ApiResponse(responseCode = "404", description = "Localidad no encontrada")
    })
    public ResponseEntity<LocalidadResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(localidadService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear localidad para un evento (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Localidad creada"),
            @ApiResponse(responseCode = "400", description = "Datos o cupos inválidos"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    public ResponseEntity<LocalidadResponse> crear(@Valid @RequestBody LocalidadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(localidadService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar localidad (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Localidad actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos o cupos inválidos"),
            @ApiResponse(responseCode = "404", description = "Localidad o evento no encontrado")
    })
    public ResponseEntity<LocalidadResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody LocalidadRequest request
    ) {
        return ResponseEntity.ok(localidadService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar localidad (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Localidad eliminada"),
            @ApiResponse(responseCode = "404", description = "Localidad no encontrada"),
            @ApiResponse(responseCode = "409", description = "La localidad tiene detalles de órdenes asociados")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        localidadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
