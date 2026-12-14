package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.ArtistaRequest;
import com.conciertos.conciertos_conectados_api.dto.ArtistaResponse;
import com.conciertos.conciertos_conectados_api.service.ArtistaService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/artistas")
@Tag(name = "Artistas", description = "Consulta pública y administración de artistas")
public class ArtistaController {

    private final ArtistaService artistaService;

    public ArtistaController(ArtistaService artistaService) {
        this.artistaService = artistaService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los artistas")
    @ApiResponse(responseCode = "200", description = "Lista de artistas")
    public ResponseEntity<List<ArtistaResponse>> listar() {
        return ResponseEntity.ok(artistaService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener artista por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Artista encontrado"),
            @ApiResponse(responseCode = "404", description = "Artista no encontrado")
    })
    public ResponseEntity<ArtistaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(artistaService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear artista (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Artista creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "Nombre de artista duplicado")
    })
    public ResponseEntity<ArtistaResponse> crear(@Valid @RequestBody ArtistaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistaService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar artista (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Artista actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Artista no encontrado"),
            @ApiResponse(responseCode = "409", description = "Nombre de artista duplicado")
    })
    public ResponseEntity<ArtistaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ArtistaRequest request
    ) {
        return ResponseEntity.ok(artistaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar artista (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Artista eliminado"),
            @ApiResponse(responseCode = "404", description = "Artista no encontrado"),
            @ApiResponse(responseCode = "409", description = "El artista está asociado a eventos")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        artistaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
