package com.conciertos.conciertos_conectados_api.controller;

import com.conciertos.conciertos_conectados_api.dto.EventoArtistaRequest;
import com.conciertos.conciertos_conectados_api.dto.EventoArtistaResponse;
import com.conciertos.conciertos_conectados_api.dto.EventoRequest;
import com.conciertos.conciertos_conectados_api.dto.EventoResponse;
import com.conciertos.conciertos_conectados_api.dto.LocalidadResponse;
import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import com.conciertos.conciertos_conectados_api.service.EventoService;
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
@RequestMapping("/api/eventos")
@Tag(name = "Eventos", description = "Gestión de conciertos, cartelera de artistas y localidades")
public class EventoController {

    private final EventoService eventoService;
    private final LocalidadService localidadService;

    public EventoController(EventoService eventoService, LocalidadService localidadService) {
        this.eventoService = eventoService;
        this.localidadService = localidadService;
    }

    @GetMapping
    @Operation(summary = "Listar eventos con filtros opcionales por estado, destacado o ciudad")
    @ApiResponse(responseCode = "200", description = "Lista de eventos")
    public ResponseEntity<List<EventoResponse>> listar(
            @RequestParam(required = false) EstadoEvento estado,
            @RequestParam(required = false) Boolean destacado,
            @RequestParam(required = false) String ciudad
    ) {
        return ResponseEntity.ok(eventoService.listar(estado, destacado, ciudad));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener evento por ID con artistas y localidades")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Evento encontrado"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    public ResponseEntity<EventoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.obtenerPorId(id));
    }

    @GetMapping("/{id}/localidades")
    @Operation(summary = "Listar localidades de un evento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de localidades"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    public ResponseEntity<List<LocalidadResponse>> listarLocalidades(@PathVariable Long id) {
        return ResponseEntity.ok(localidadService.listarPorEvento(id));
    }

    @GetMapping("/{id}/artistas")
    @Operation(summary = "Listar artistas de un evento ordenados por presentación")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de artistas del evento"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    public ResponseEntity<List<EventoArtistaResponse>> listarArtistas(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.listarArtistasDeEvento(id));
    }

    @PostMapping
    @Operation(summary = "Crear evento (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Evento creado"),
            @ApiResponse(responseCode = "400", description = "Datos o fechas inválidas"),
            @ApiResponse(responseCode = "404", description = "Recinto no encontrado")
    })
    public ResponseEntity<EventoResponse> crear(@Valid @RequestBody EventoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar evento (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Evento actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos o fechas inválidas"),
            @ApiResponse(responseCode = "404", description = "Evento o recinto no encontrado")
    })
    public ResponseEntity<EventoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody EventoRequest request
    ) {
        return ResponseEntity.ok(eventoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar evento (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Evento eliminado"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        eventoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/artistas")
    @Operation(summary = "Asociar o actualizar artista en un evento (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Artista asociado al evento"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Evento o artista no encontrado")
    })
    public ResponseEntity<EventoArtistaResponse> asignarArtista(
            @PathVariable Long id,
            @Valid @RequestBody EventoArtistaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.asignarArtista(id, request));
    }

    @DeleteMapping("/{id}/artistas/{idArtista}")
    @Operation(summary = "Desvincular artista de un evento (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Artista removido del evento"),
            @ApiResponse(responseCode = "404", description = "Relación evento-artista no encontrada")
    })
    public ResponseEntity<Void> removerArtista(@PathVariable Long id, @PathVariable Long idArtista) {
        eventoService.removerArtista(id, idArtista);
        return ResponseEntity.noContent().build();
    }
}
