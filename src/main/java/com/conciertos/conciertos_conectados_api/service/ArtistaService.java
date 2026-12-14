package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.ArtistaRequest;
import com.conciertos.conciertos_conectados_api.dto.ArtistaResponse;
import com.conciertos.conciertos_conectados_api.entity.Artista;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.repository.ArtistaRepository;
import com.conciertos.conciertos_conectados_api.repository.EventoArtistaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArtistaService {

    private final ArtistaRepository artistaRepository;
    private final EventoArtistaRepository eventoArtistaRepository;

    public ArtistaService(ArtistaRepository artistaRepository, EventoArtistaRepository eventoArtistaRepository) {
        this.artistaRepository = artistaRepository;
        this.eventoArtistaRepository = eventoArtistaRepository;
    }

    @Transactional(readOnly = true)
    public List<ArtistaResponse> listar() {
        return artistaRepository.findAll().stream()
                .map(ArtistaService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArtistaResponse obtenerPorId(Long idArtista) {
        return toResponse(buscarEntidad(idArtista));
    }

    @Transactional
    public ArtistaResponse crear(ArtistaRequest request) {
        String nombre = request.nombre().trim();
        if (artistaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe un artista con el nombre: " + nombre);
        }

        Artista artista = new Artista();
        aplicarDatos(artista, request, nombre);
        return toResponse(artistaRepository.save(artista));
    }

    @Transactional
    public ArtistaResponse actualizar(Long idArtista, ArtistaRequest request) {
        Artista artista = buscarEntidad(idArtista);
        String nombre = request.nombre().trim();

        artistaRepository.findByNombreIgnoreCase(nombre)
                .filter(existente -> !existente.getIdArtista().equals(idArtista))
                .ifPresent(existente -> {
                    throw new ConflictoException("Ya existe otro artista con el nombre: " + nombre);
                });

        aplicarDatos(artista, request, nombre);
        return toResponse(artistaRepository.save(artista));
    }

    @Transactional
    public void eliminar(Long idArtista) {
        Artista artista = buscarEntidad(idArtista);
        if (eventoArtistaRepository.existsByArtistaIdArtista(idArtista)) {
            throw new ConflictoException("No se puede eliminar el artista porque está asociado a eventos");
        }
        artistaRepository.delete(artista);
    }

    public Artista buscarEntidad(Long idArtista) {
        return artistaRepository.findById(idArtista)
                .orElseThrow(() -> new RecursoNoEncontradoException("Artista no encontrado con id: " + idArtista));
    }

    private void aplicarDatos(Artista artista, ArtistaRequest request, String nombre) {
        artista.setNombre(nombre);
        artista.setGenero(request.genero() != null ? request.genero().trim() : null);
        artista.setGiraActual(request.giraActual() != null ? request.giraActual().trim() : null);
    }

    public static ArtistaResponse toResponse(Artista artista) {
        return new ArtistaResponse(
                artista.getIdArtista(),
                artista.getNombre(),
                artista.getGenero(),
                artista.getGiraActual()
        );
    }
}
