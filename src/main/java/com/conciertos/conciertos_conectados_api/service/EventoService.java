package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.EventoArtistaRequest;
import com.conciertos.conciertos_conectados_api.dto.EventoArtistaResponse;
import com.conciertos.conciertos_conectados_api.dto.EventoRequest;
import com.conciertos.conciertos_conectados_api.dto.EventoResponse;
import com.conciertos.conciertos_conectados_api.dto.LocalidadResponse;
import com.conciertos.conciertos_conectados_api.entity.Artista;
import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import com.conciertos.conciertos_conectados_api.entity.Evento;
import com.conciertos.conciertos_conectados_api.entity.EventoArtista;
import com.conciertos.conciertos_conectados_api.entity.EventoArtistaId;
import com.conciertos.conciertos_conectados_api.entity.Recinto;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.exception.ReglaNegocioException;
import com.conciertos.conciertos_conectados_api.repository.EventoArtistaRepository;
import com.conciertos.conciertos_conectados_api.repository.EventoRepository;
import com.conciertos.conciertos_conectados_api.repository.LocalidadRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final RecintoService recintoService;
    private final ArtistaService artistaService;
    private final EventoArtistaRepository eventoArtistaRepository;
    private final LocalidadRepository localidadRepository;

    public EventoService(
            EventoRepository eventoRepository,
            RecintoService recintoService,
            ArtistaService artistaService,
            EventoArtistaRepository eventoArtistaRepository,
            LocalidadRepository localidadRepository
    ) {
        this.eventoRepository = eventoRepository;
        this.recintoService = recintoService;
        this.artistaService = artistaService;
        this.eventoArtistaRepository = eventoArtistaRepository;
        this.localidadRepository = localidadRepository;
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> listar(EstadoEvento estado, Boolean destacado, String ciudad) {
        List<Evento> eventos;
        if (estado != null) {
            eventos = eventoRepository.findByEstadoOrderByFechaInicioAsc(estado);
        } else if (Boolean.TRUE.equals(destacado)) {
            eventos = eventoRepository.findByEsDestacadoTrueOrderByFechaInicioAsc();
        } else if (ciudad != null && !ciudad.isBlank()) {
            eventos = eventoRepository.findByRecintoCiudadIgnoreCaseOrderByFechaInicioAsc(ciudad.trim());
        } else {
            eventos = eventoRepository.findAllByOrderByFechaInicioAsc();
        }
        return eventos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse obtenerPorId(Long idEvento) {
        return toResponse(buscarEntidad(idEvento));
    }

    @Transactional
    public EventoResponse crear(EventoRequest request) {
        validarFechas(request.fechaInicio(), request.fechaFin());
        Recinto recinto = recintoService.buscarEntidad(request.idRecinto());

        Evento evento = new Evento();
        aplicarDatos(evento, recinto, request);
        evento.setCreadoEn(LocalDateTime.now());
        if (evento.getEstado() == null) {
            evento.setEstado(EstadoEvento.PROGRAMADO);
        }
        if (evento.getEsDestacado() == null) {
            evento.setEsDestacado(Boolean.FALSE);
        }

        return toResponse(eventoRepository.save(evento));
    }

    @Transactional
    public EventoResponse actualizar(Long idEvento, EventoRequest request) {
        validarFechas(request.fechaInicio(), request.fechaFin());
        Evento evento = buscarEntidad(idEvento);
        Recinto recinto = recintoService.buscarEntidad(request.idRecinto());

        aplicarDatos(evento, recinto, request);
        return toResponse(eventoRepository.save(evento));
    }

    @Transactional
    public void eliminar(Long idEvento) {
        Evento evento = buscarEntidad(idEvento);
        eventoRepository.delete(evento);
    }

    @Transactional(readOnly = true)
    public List<EventoArtistaResponse> listarArtistasDeEvento(Long idEvento) {
        if (!eventoRepository.existsById(idEvento)) {
            throw new RecursoNoEncontradoException("Evento no encontrado con id: " + idEvento);
        }
        return eventoArtistaRepository.findByEventoIdEventoOrderByOrdenPresentacionAsc(idEvento).stream()
                .map(EventoService::toArtistaResponse)
                .toList();
    }

    @Transactional
    public EventoArtistaResponse asignarArtista(Long idEvento, EventoArtistaRequest request) {
        Evento evento = buscarEntidad(idEvento);
        Artista artista = artistaService.buscarEntidad(request.idArtista());

        EventoArtistaId id = new EventoArtistaId(idEvento, artista.getIdArtista());
        EventoArtista relacion = eventoArtistaRepository.findById(id).orElseGet(EventoArtista::new);
        relacion.setId(id);
        relacion.setEvento(evento);
        relacion.setArtista(artista);
        relacion.setOrdenPresentacion(request.ordenPresentacion());
        relacion.setEsPrincipal(request.esPrincipal());

        return toArtistaResponse(eventoArtistaRepository.save(relacion));
    }

    @Transactional
    public void removerArtista(Long idEvento, Long idArtista) {
        EventoArtistaId id = new EventoArtistaId(idEvento, idArtista);
        if (!eventoArtistaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException(
                    "El artista " + idArtista + " no está asociado al evento " + idEvento);
        }
        eventoArtistaRepository.deleteById(id);
    }

    public Evento buscarEntidad(Long idEvento) {
        return eventoRepository.findById(idEvento)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + idEvento));
    }

    private void validarFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new ReglaNegocioException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
    }

    private void aplicarDatos(Evento evento, Recinto recinto, EventoRequest request) {
        evento.setRecinto(recinto);
        evento.setTitulo(request.titulo().trim());
        evento.setDescripcion(request.descripcion() != null ? request.descripcion().trim() : null);
        evento.setFechaInicio(request.fechaInicio());
        evento.setFechaFin(request.fechaFin());
        if (request.esDestacado() != null) {
            evento.setEsDestacado(request.esDestacado());
        }
        if (request.estado() != null) {
            evento.setEstado(request.estado());
        }
    }

    private EventoResponse toResponse(Evento evento) {
        List<EventoArtistaResponse> artistas = eventoArtistaRepository
                .findByEventoIdEventoOrderByOrdenPresentacionAsc(evento.getIdEvento())
                .stream()
                .map(EventoService::toArtistaResponse)
                .toList();

        List<LocalidadResponse> localidades = localidadRepository
                .findByEventoIdEvento(evento.getIdEvento())
                .stream()
                .map(LocalidadService::toResponse)
                .toList();

        return new EventoResponse(
                evento.getIdEvento(),
                RecintoService.toResponse(evento.getRecinto()),
                evento.getTitulo(),
                evento.getDescripcion(),
                evento.getFechaInicio(),
                evento.getFechaFin(),
                evento.getEsDestacado(),
                evento.getEstado(),
                evento.getCreadoEn(),
                artistas,
                localidades
        );
    }

    private static EventoArtistaResponse toArtistaResponse(EventoArtista ea) {
        Artista artista = ea.getArtista();
        return new EventoArtistaResponse(
                artista.getIdArtista(),
                artista.getNombre(),
                artista.getGenero(),
                artista.getGiraActual(),
                ea.getOrdenPresentacion(),
                ea.getEsPrincipal()
        );
    }
}
