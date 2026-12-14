package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.RecintoRequest;
import com.conciertos.conciertos_conectados_api.dto.RecintoResponse;
import com.conciertos.conciertos_conectados_api.service.RecintoService;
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
@RequestMapping("/api/recintos")
@Tag(name = "Recintos", description = "Consulta pública y administración de recintos")
public class RecintoController {

    private final RecintoService recintoService;

    public RecintoController(RecintoService recintoService) {
        this.recintoService = recintoService;
    }

    @GetMapping
    @Operation(summary = "Listar recintos con filtro opcional por ciudad")
    @ApiResponse(responseCode = "200", description = "Lista de recintos")
    public ResponseEntity<List<RecintoResponse>> listar(@RequestParam(required = false) String ciudad) {
        return ResponseEntity.ok(recintoService.listar(ciudad));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener recinto por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recinto encontrado"),
            @ApiResponse(responseCode = "404", description = "Recinto no encontrado")
    })
    public ResponseEntity<RecintoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(recintoService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear recinto (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recinto creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public ResponseEntity<RecintoResponse> crear(@Valid @RequestBody RecintoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recintoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar recinto (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recinto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Recinto no encontrado")
    })
    public ResponseEntity<RecintoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RecintoRequest request
    ) {
        return ResponseEntity.ok(recintoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar recinto (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recinto eliminado"),
            @ApiResponse(responseCode = "404", description = "Recinto no encontrado"),
            @ApiResponse(responseCode = "409", description = "El recinto tiene eventos asociados")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        recintoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
